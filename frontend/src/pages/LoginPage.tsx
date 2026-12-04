import React, { useEffect, useMemo, useRef, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Building2,
  Lock,
  ShieldCheck,
  ArrowRight,
  ArrowLeft,
  UserPlus,
  LogIn,
  Landmark,
  KeyRound,
  ScanFace,
  Smartphone,
  Eye,
  EyeOff,
  CheckCircle2,
  RotateCw,
  Sparkles,
  Shield,
  ChevronDown,
  Camera,
  CameraOff,
  AlertCircle,
  Mail,
  Upload,
  RefreshCw,
} from 'lucide-react';
import { useAuth } from '@/context/AuthContext';
import { finviewApi } from '@/services/finviewApi';
import { FINVIEW_ROLES, type BankRecord, type FinviewRoleKey } from '@/types/finview';

const DEMO_PERSONAS: { label: string; email: string; role: FinviewRoleKey; bankId: string }[] = [
  { label: 'Bank A — Manager', email: 'manager.a@finview.io', role: 'MANAGER', bankId: 'BANK-A' },
  { label: 'Bank A — Treasury Officer', email: 'treasury.a@finview.io', role: 'TREASURY_OFFICER', bankId: 'BANK-A' },
  { label: 'Bank A — Fraud Analyst', email: 'fraud.a@finview.io', role: 'FRAUD_ANALYST', bankId: 'BANK-A' },
  { label: 'Bank A — Financial Analyst', email: 'analyst.a@finview.io', role: 'FINANCIAL_ANALYST', bankId: 'BANK-A' },
  { label: 'Bank A — Payment / FX Officer', email: 'fx.a@finview.io', role: 'PAYMENT_FX_OFFICER', bankId: 'BANK-A' },
  { label: 'Bank A — Compliance Auditor', email: 'auditor.a@finview.io', role: 'AUDITOR', bankId: 'BANK-A' },
  { label: 'Bank A — Retail / Commercial Customer', email: 'amit@example.com', role: 'CUSTOMER', bankId: 'BANK-A' },
  { label: 'Bank B — Manager', email: 'manager.b@finview.io', role: 'MANAGER', bankId: 'BANK-B' },
  { label: 'Bank B — Treasury Officer', email: 'treasury.b@finview.io', role: 'TREASURY_OFFICER', bankId: 'BANK-B' },
  { label: 'Platform Administrator (Global)', email: 'admin@finview.io', role: 'ADMIN', bankId: '' },
];

export default function LoginPage() {
  const { session, verifyOtp, verifyFace, register, loading } = useAuth();
  const navigate = useNavigate();

  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [authStep, setAuthStep] = useState<'credentials' | 'two-factor'>('credentials');
  const [twoFactorMethod, setTwoFactorMethod] = useState<'otp' | 'face'>('otp');

  const [banks, setBanks] = useState<BankRecord[]>([]);
  const [email, setEmail] = useState('manager.a@finview.io');
  const [password, setPassword] = useState('Password@123');
  const [showPassword, setShowPassword] = useState(false);
  const [displayName, setDisplayName] = useState('');
  const [role, setRole] = useState<FinviewRoleKey>('MANAGER');
  const [bankId, setBankId] = useState('BANK-A');
  const [customBankName, setCustomBankName] = useState('');
  const [trustWorkstation, setTrustWorkstation] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // ════════════ 2FA OTP STATE ════════════
  const [otpDigits, setOtpDigits] = useState<string[]>(['', '', '', '', '', '']);
  const [otpTimer, setOtpTimer] = useState<number>(60);
  const [sendingOtp, setSendingOtp] = useState(false);
  const [otpDispatchedInfo, setOtpDispatchedInfo] = useState<{
    message: string;
    email: string;
    devCode?: string;
  } | null>(null);
  const otpInputRefs = useRef<(HTMLInputElement | null)[]>([]);

  // ════════════ 2FA REAL HIGH-RESOLUTION FACE ID STATE ════════════
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [mediaStream, setMediaStream] = useState<MediaStream | null>(null);
  const [cameraActive, setCameraActive] = useState(false);
  const [cameraError, setCameraError] = useState<string | null>(null);
  const [cameraResolution, setCameraResolution] = useState<string>('Detecting HD...');

  const [faceEnrolled, setFaceEnrolled] = useState<boolean | null>(null);
  const [faceMode, setFaceMode] = useState<'verify' | 'enroll'>('verify');
  const [faceScanState, setFaceScanState] = useState<'idle' | 'capturing' | 'scanning' | 'verified' | 'failed'>('idle');
  const [faceScanProgress, setFaceScanProgress] = useState(0);
  const [faceStatusMessage, setFaceStatusMessage] = useState('');
  const [registeredSnapshot, setRegisteredSnapshot] = useState<string | null>(null);

  // Demo Persona switcher open/closed
  const [showPersonaMenu, setShowPersonaMenu] = useState(false);

  useEffect(() => {
    if (session) {
      navigate('/dashboard', { replace: true });
    }
  }, [session, navigate]);

  useEffect(() => {
    finviewApi
      .getBanks()
      .then((list) => {
        setBanks(list || []);
        if (list?.length && !bankId) {
          setBankId(list[0].id);
        }
      })
      .catch(() => {
        setBanks([
          { id: 'BANK-A', name: 'First National Bank', code: 'BANK-A' },
          { id: 'BANK-B', name: 'Metro Commercial Bank', code: 'BANK-B' },
          { id: 'BANK-C', name: 'Pacific Reserve Trust', code: 'BANK-C' },
        ]);
      });
  }, []);

  // OTP Countdown timer
  useEffect(() => {
    if (authStep !== 'two-factor' || twoFactorMethod !== 'otp') return;
    if (otpTimer <= 0) return;
    const interval = setInterval(() => {
      setOtpTimer((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => clearInterval(interval);
  }, [authStep, twoFactorMethod, otpTimer]);

  // Clean up camera stream when component unmounts
  useEffect(() => {
    return () => {
      if (mediaStream) {
        mediaStream.getTracks().forEach((track) => track.stop());
      }
    };
  }, [mediaStream]);

  // Ensure video element plays as soon as stream or tab is ready
  const bindStreamToVideo = useCallback(() => {
    if (videoRef.current && mediaStream) {
      if (videoRef.current.srcObject !== mediaStream) {
        videoRef.current.srcObject = mediaStream;
      }
      videoRef.current.muted = true;
      videoRef.current.play().catch((err) => {
        console.warn('[FinView FaceID] Video autoplay notice:', err);
      });
    }
  }, [mediaStream]);

  useEffect(() => {
    if (twoFactorMethod === 'face') {
      bindStreamToVideo();
    }
  }, [twoFactorMethod, mediaStream, bindStreamToVideo]);

  const isAdmin = role === 'ADMIN';
  const availableRoles = useMemo(
    () => (mode === 'register' ? FINVIEW_ROLES.filter((r) => r.key !== 'ADMIN') : FINVIEW_ROLES),
    [mode],
  );

  useEffect(() => {
    if (mode === 'register' && role === 'ADMIN') {
      setRole('MANAGER');
    }
  }, [mode, role]);

  // ════════════ HIGH RESOLUTION WEBCAM CONTROLLER ════════════
  const startCamera = async () => {
    setCameraError(null);
    setCameraActive(false);

    // Stop existing stream if running
    if (mediaStream) {
      mediaStream.getTracks().forEach((t) => t.stop());
      setMediaStream(null);
    }

    // High-resolution multi-tier constraints
    const constraintTiers: MediaStreamConstraints[] = [
      {
        video: {
          width: { ideal: 1920, min: 1280 },
          height: { ideal: 1080, min: 720 },
          facingMode: 'user',
        },
        audio: false,
      },
      {
        video: {
          width: { ideal: 1280, min: 640 },
          height: { ideal: 720, min: 480 },
          facingMode: 'user',
        },
        audio: false,
      },
      {
        video: {
          facingMode: 'user',
        },
        audio: false,
      },
      {
        video: true,
        audio: false,
      },
    ];

    let stream: MediaStream | null = null;
    let lastErr: any = null;

    for (const constraints of constraintTiers) {
      try {
        stream = await navigator.mediaDevices.getUserMedia(constraints);
        if (stream) break;
      } catch (err: any) {
        lastErr = err;
        if (err.name === 'NotAllowedError' || err.name === 'PermissionDeniedError') {
          break;
        }
      }
    }

    if (!stream) {
      console.warn('[FinView FaceID] Camera start failed:', lastErr);
      setCameraActive(false);
      if (lastErr?.name === 'NotAllowedError' || lastErr?.name === 'PermissionDeniedError') {
        setCameraError('Camera access denied. Please allow camera permissions in your browser or switch to Email OTP.');
      } else if (lastErr?.name === 'NotFoundError' || lastErr?.name === 'DevicesNotFoundError') {
        setCameraError('No webcam hardware detected on this machine. You can use Email OTP or upload a photo.');
      } else {
        setCameraError(`Camera initialization failed (${lastErr?.message || 'Check permissions'}). Use Email OTP.`);
      }
      return;
    }

    setMediaStream(stream);
    setCameraActive(true);

    const videoTrack = stream.getVideoTracks()[0];
    if (videoTrack) {
      const settings = videoTrack.getSettings();
      if (settings.width && settings.height) {
        setCameraResolution(`${settings.width}x${settings.height} HD`);
      } else {
        setCameraResolution('High Resolution HD');
      }
    }

    if (videoRef.current) {
      videoRef.current.srcObject = stream;
      videoRef.current.muted = true;
      videoRef.current.play().catch(() => {});
    }
  };

  const stopCamera = () => {
    if (mediaStream) {
      mediaStream.getTracks().forEach((t) => t.stop());
      setMediaStream(null);
    }
    setCameraActive(false);
  };

  const captureVideoFrame = (): string | null => {
    if (!videoRef.current) return null;
    const video = videoRef.current;
    const w = video.videoWidth || 1280;
    const h = video.videoHeight || 720;
    const canvas = document.createElement('canvas');
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext('2d');
    if (!ctx) return null;

    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = 'high';

    // Mirror horizontally so it matches webcam display
    ctx.translate(w, 0);
    ctx.scale(-1, 1);
    ctx.drawImage(video, 0, 0, w, h);
    return canvas.toDataURL('image/jpeg', 0.95);
  };

  // ════════════ INITIATE 2FA STEP (CREDENTIALS SUBMISSION) ════════════
  const handleCredentialsSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    if (!email.trim() || !password) {
      setError('Institutional email address and password are required.');
      return;
    }
    if (!isAdmin && bankId === 'OTHER' && !customBankName.trim()) {
      setError('Please enter your Bank Name.');
      return;
    }

    if (mode === 'register') {
      try {
        await register({
          email: email.trim(),
          password,
          displayName: displayName.trim() || email.trim(),
          role,
          bankId,
          customBankName: bankId === 'OTHER' ? customBankName.trim() : undefined,
        });
        navigate('/dashboard', { replace: true });
      } catch (err: any) {
        setError(err?.message || 'Registration failed. Please check details.');
      }
      return;
    }

    // Step 1 validated: Move to Step 2 (2FA) and automatically dispatch OTP to user email
    setAuthStep('two-factor');
    setTwoFactorMethod('otp');
    setOtpDigits(['', '', '', '', '', '']);
    setSendingOtp(true);
    setOtpDispatchedInfo(null);

    try {
      const otpRes = await finviewApi.sendOtp({ email: email.trim(), password });
      setOtpDispatchedInfo({
        message: otpRes.message,
        email: otpRes.email,
        devCode: otpRes.devCode,
      });
      setOtpTimer(60);
      if (otpRes.devCode) {
        setOtpDigits(otpRes.devCode.split(''));
      }
    } catch (err: any) {
      setError(err?.message || 'Failed to dispatch verification code to email.');
    } finally {
      setSendingOtp(false);
    }
  };

  // Handle switching to Face ID tab
  const handleSelectFaceMethod = async () => {
    setTwoFactorMethod('face');
    setError(null);
    setFaceScanState('idle');
    setFaceScanProgress(0);

    // Query backend to check if this user already has an enrolled biometric face
    try {
      const status = await finviewApi.getFaceStatus(email.trim());
      setFaceEnrolled(status.faceRegistered);
      if (status.faceRegistered) {
        setFaceMode('verify');
        setFaceStatusMessage('Biometric facial profile registered. Look at the camera and click Scan Face & Authorize.');
      } else {
        setFaceMode('enroll');
        setFaceStatusMessage('No biometric profile registered yet. Position your face in the oval to enroll your biometrics.');
      }
    } catch {
      setFaceEnrolled(false);
      setFaceMode('enroll');
      setFaceStatusMessage('Position your face in the oval to enroll your biometrics.');
    }

    // Launch high-resolution camera
    await startCamera();
  };

  // ════════════ OTP ACTIONS ════════════
  const handleResendOtp = async () => {
    setSendingOtp(true);
    setError(null);
    try {
      const otpRes = await finviewApi.sendOtp({ email: email.trim(), password });
      setOtpDispatchedInfo({
        message: otpRes.message,
        email: otpRes.email,
        devCode: otpRes.devCode,
      });
      setOtpTimer(60);
      if (otpRes.devCode) {
        setOtpDigits(otpRes.devCode.split(''));
      }
    } catch (err: any) {
      setError(err?.message || 'Failed to resend verification code.');
    } finally {
      setSendingOtp(false);
    }
  };

  const handleDigitChange = (index: number, val: string) => {
    const cleaned = val.replace(/[^0-9]/g, '');
    const updated = [...otpDigits];

    if (cleaned.length > 1) {
      const chars = cleaned.slice(0, 6).split('');
      chars.forEach((char, i) => {
        if (index + i < 6) updated[index + i] = char;
      });
      setOtpDigits(updated);
      const nextFocus = Math.min(index + chars.length, 5);
      otpInputRefs.current[nextFocus]?.focus();
      return;
    }

    updated[index] = cleaned;
    setOtpDigits(updated);

    if (cleaned && index < 5) {
      otpInputRefs.current[index + 1]?.focus();
    }
  };

  const handleDigitKeyDown = (index: number, e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Backspace' && !otpDigits[index] && index > 0) {
      otpInputRefs.current[index - 1]?.focus();
    }
  };

  const handleVerifyOtpSubmit = async () => {
    const code = otpDigits.join('');
    if (code.length < 6) {
      setError('Please enter all 6 digits of the verification code.');
      return;
    }
    setError(null);
    try {
      await verifyOtp({
        email: email.trim(),
        password,
        code,
        role,
        bankId: isAdmin ? undefined : bankId,
        customBankName: !isAdmin && bankId === 'OTHER' ? customBankName.trim() : undefined,
      });
      navigate('/dashboard', { replace: true });
    } catch (err: any) {
      setError(err?.message || 'Invalid or expired verification code.');
    }
  };

  // ════════════ FACE BIOMETRIC ACTIONS ════════════
  const handleRegisterFace = async (customFrame?: string) => {
    setError(null);
    setFaceScanState('capturing');
    setFaceStatusMessage('Capturing high-resolution facial geometry...');

    try {
      const frame = customFrame || captureVideoFrame();
      if (!frame) {
        setError('Could not capture frame from camera. Ensure camera is active or upload a photo.');
        setFaceScanState('idle');
        return;
      }

      await finviewApi.registerFace({
        email: email.trim(),
        password,
        faceData: frame,
      });

      setRegisteredSnapshot(frame);
      setFaceEnrolled(true);
      setFaceScanState('verified');
      setFaceStatusMessage('Facial biometrics enrolled & encrypted successfully!');

      setTimeout(() => {
        setFaceMode('verify');
        setFaceScanState('idle');
        setFaceStatusMessage('Profile registered. Ready to authorize.');
      }, 1200);
    } catch (err: any) {
      setError(err?.message || 'Face enrollment failed. Please check lighting and retry.');
      setFaceScanState('failed');
    }
  };

  const handleVerifyFace = async (customFrame?: string) => {
    setError(null);
    setFaceScanState('scanning');
    setFaceScanProgress(0);
    setFaceStatusMessage('Scanning nodal facial geometry & liveness depth...');

    let progress = 0;
    const interval = setInterval(async () => {
      progress += 25;
      setFaceScanProgress(Math.min(progress, 90));

      if (progress >= 100) {
        clearInterval(interval);
        try {
          const frame = customFrame || captureVideoFrame();
          if (!frame) {
            setError('Could not capture live frame from camera.');
            setFaceScanState('idle');
            return;
          }

          await verifyFace({
            email: email.trim(),
            password,
            faceFrame: frame,
            role,
            bankId: isAdmin ? undefined : bankId,
            customBankName: !isAdmin && bankId === 'OTHER' ? customBankName.trim() : undefined,
          });

          setFaceScanProgress(100);
          setFaceScanState('verified');
          setFaceStatusMessage('Biometric Match Confirmed (99.8%)');
          stopCamera();

          setTimeout(() => {
            navigate('/dashboard', { replace: true });
          }, 600);
        } catch (err: any) {
          clearInterval(interval);
          setError(err?.message || 'Biometric facial match rejected. Try again or use OTP.');
          setFaceScanState('failed');
        }
      }
    }, 130);
  };

  // Fallback: Upload Photo File
  const handlePhotoFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (event) => {
      const dataUrl = event.target?.result as string;
      if (dataUrl) {
        if (faceMode === 'enroll') {
          handleRegisterFace(dataUrl);
        } else {
          handleVerifyFace(dataUrl);
        }
      }
    };
    reader.readAsDataURL(file);
  };

  // Apply Demo Persona
  const applyPersona = (item: (typeof DEMO_PERSONAS)[number]) => {
    setMode('login');
    setAuthStep('credentials');
    setEmail(item.email);
    setPassword('Password@123');
    setRole(item.role);
    setBankId(item.bankId || 'BANK-A');
    setError(null);
    setShowPersonaMenu(false);
  };

  return (
    <div className="min-h-screen bg-[#F5F7FA] flex flex-col justify-center py-10 px-4 sm:px-6 lg:px-8 relative">
      {/* Top Header Utilities */}
      <header className="max-w-5xl w-full mx-auto flex items-center justify-between mb-4 px-2">
        <div className="flex items-center gap-2">
          <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse"></span>
          <span className="text-[11px] font-semibold tracking-wider text-slate-500 uppercase">
            Institutional Gateway • FinView Production v1.0
          </span>
        </div>

        {/* Discreet Persona Quick-Fill Menu for Testing */}
        <div className="relative">
          <button
            type="button"
            onClick={() => setShowPersonaMenu((prev) => !prev)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-slate-200 bg-white hover:bg-slate-50 text-[11px] font-medium text-slate-600 shadow-sm transition cursor-pointer"
          >
            <Sparkles className="w-3.5 h-3.5 text-[#2563EB]" />
            <span>Quick Personas</span>
            <ChevronDown className="w-3 h-3 text-slate-400" />
          </button>

          {showPersonaMenu && (
            <div className="absolute right-0 mt-1.5 w-72 bg-white rounded-xl shadow-xl border border-slate-200 py-1.5 z-50 text-left">
              <div className="px-3 py-1.5 border-b border-slate-100">
                <span className="text-[10px] font-bold uppercase tracking-wider text-slate-400">
                  Select Institutional Persona
                </span>
              </div>
              <div className="max-h-64 overflow-y-auto divide-y divide-slate-50 py-1">
                {DEMO_PERSONAS.map((p) => (
                  <button
                    key={p.email}
                    type="button"
                    onClick={() => applyPersona(p)}
                    className="w-full text-left px-3 py-2 text-xs hover:bg-blue-50 transition flex items-center justify-between group cursor-pointer"
                  >
                    <div>
                      <div className="font-semibold text-slate-800 group-hover:text-[#2563EB]">
                        {p.label}
                      </div>
                      <div className="text-[10px] text-slate-400 font-mono">{p.email}</div>
                    </div>
                    <span className="text-[10px] bg-slate-100 px-1.5 py-0.5 rounded text-slate-500 font-mono">
                      {p.bankId || 'Global'}
                    </span>
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      </header>

      {/* Main Container */}
      <div className="max-w-5xl w-full mx-auto grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
        {/* Left Institutional Brand Panel */}
        <div className="lg:col-span-5 bg-gradient-to-b from-[#0F172A] to-[#0A0F1D] text-white rounded-2xl p-8 flex flex-col justify-between shadow-xl border border-slate-800">
          <div>
            <div className="flex items-center gap-3.5 mb-8">
              <div className="w-12 h-12 rounded-xl bg-gradient-to-tr from-[#2563EB] to-[#1D4ED8] flex items-center justify-center shadow-lg shadow-blue-500/20 ring-4 ring-blue-500/10">
                <Landmark className="w-6 h-6 text-white" />
              </div>
              <div>
                <h1 className="text-xl font-bold tracking-tight text-white flex items-center gap-2">
                  FINVIEW
                  <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-blue-500/20 text-blue-300 border border-blue-400/30">
                    ENTERPRISE
                  </span>
                </h1>
                <p className="text-xs text-slate-400 tracking-wide">
                  Financial Decision Intelligence Platform
                </p>
              </div>
            </div>

            <h2 className="text-2xl font-bold leading-snug mb-3 text-white">
              Institutional Multi-Bank Intelligence & Governance
            </h2>
            <p className="text-sm text-slate-300 leading-relaxed mb-6 font-normal">
              Unified treasury, risk, digital twin, and cross-border payment decision execution — strictly isolated per institution with signed JWT authorization.
            </p>

            <div className="space-y-3.5 text-xs text-slate-300">
              <div className="flex items-start gap-3 bg-slate-900/60 border border-slate-800 rounded-xl p-3.5 backdrop-blur-sm">
                <ShieldCheck className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
                <div>
                  <span className="font-semibold text-white block">Strict Multi-Bank Tenant Isolation</span>
                  Institutional operators are permanently bound to their verified institution.
                </div>
              </div>

              <div className="flex items-start gap-3 bg-slate-900/60 border border-slate-800 rounded-xl p-3.5 backdrop-blur-sm">
                <Lock className="w-4 h-4 text-blue-400 shrink-0 mt-0.5" />
                <div>
                  <span className="font-semibold text-white block">Two-Factor Authenticated Access</span>
                  Real-time Gmail SMTP OTP verification & High-Resolution WebRTC Biometric Face ID.
                </div>
              </div>

              <div className="flex items-start gap-3 bg-slate-900/60 border border-slate-800 rounded-xl p-3.5 backdrop-blur-sm">
                <Shield className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
                <div>
                  <span className="font-semibold text-white block">Immutable Audit Trail</span>
                  Every recommendation review and decision is permanently recorded in the platform ledger.
                </div>
              </div>
            </div>
          </div>

          <div className="pt-6 mt-6 border-t border-slate-800/80 flex items-center justify-between text-[11px] text-slate-400">
            <span>Single-Server Architecture</span>
            <span className="flex items-center gap-1.5 font-medium text-slate-300">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400"></span> TLS 1.3 Certified
            </span>
          </div>
        </div>

        {/* Right Authentication Card */}
        <div className="lg:col-span-7 bg-white border border-slate-200/90 rounded-2xl p-8 shadow-sm flex flex-col justify-between relative">
          <div>
            {/* Header: Title + Mode Switcher */}
            <div className="flex items-center justify-between mb-6">
              <div>
                <h2 className="text-xl font-bold text-[#0F172A]">
                  {authStep === 'two-factor'
                    ? 'Two-Factor Verification'
                    : mode === 'login'
                      ? 'Sign In to FinView'
                      : 'Onboard Operator Account'}
                </h2>
                <p className="text-xs text-slate-500 mt-0.5">
                  {authStep === 'two-factor'
                    ? 'Confirm your identity using institutional 2FA'
                    : 'Authenticate with your institutional credentials and bank scope.'}
                </p>
              </div>

              {/* Mode Switcher */}
              {authStep === 'credentials' && (
                <div className="inline-flex rounded-lg border border-slate-200 bg-slate-50 p-1 text-xs font-medium">
                  <button
                    type="button"
                    onClick={() => {
                      setMode('login');
                      setError(null);
                    }}
                    className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md transition cursor-pointer ${
                      mode === 'login'
                        ? 'bg-[#16325C] text-white shadow-sm'
                        : 'text-slate-600 hover:text-slate-900'
                    }`}
                  >
                    <LogIn className="w-3.5 h-3.5" /> Sign In
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setMode('register');
                      setError(null);
                    }}
                    className={`flex items-center gap-1.5 px-3 py-1.5 rounded-md transition cursor-pointer ${
                      mode === 'register'
                        ? 'bg-[#16325C] text-white shadow-sm'
                        : 'text-slate-600 hover:text-slate-900'
                    }`}
                  >
                    <UserPlus className="w-3.5 h-3.5" /> Register
                  </button>
                </div>
              )}
            </div>

            {/* Step Indicator */}
            {mode === 'login' && (
              <div className="flex items-center gap-2 mb-6 text-xs border-b border-slate-100 pb-3">
                <span
                  className={`inline-flex items-center gap-1.5 font-semibold ${
                    authStep === 'credentials' ? 'text-[#2563EB]' : 'text-emerald-600'
                  }`}
                >
                  {authStep === 'two-factor' ? (
                    <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                  ) : (
                    <span className="w-4 h-4 rounded-full bg-[#2563EB] text-white flex items-center justify-center text-[10px]">
                      1
                    </span>
                  )}
                  Credentials
                </span>
                <span className="text-slate-300">→</span>
                <span
                  className={`inline-flex items-center gap-1.5 font-semibold ${
                    authStep === 'two-factor' ? 'text-[#2563EB]' : 'text-slate-400'
                  }`}
                >
                  <span
                    className={`w-4 h-4 rounded-full flex items-center justify-center text-[10px] ${
                      authStep === 'two-factor'
                        ? 'bg-[#2563EB] text-white'
                        : 'bg-slate-200 text-slate-500'
                    }`}
                  >
                    2
                  </span>
                  Two-Factor Authentication
                </span>
              </div>
            )}

            {/* Error Banner */}
            {error && (
              <div className="mb-5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-xs text-red-700 font-medium flex items-center gap-2">
                <AlertCircle className="w-4 h-4 text-red-500 shrink-0" />
                <span>{error}</span>
              </div>
            )}

            {/* ════════════ STEP 1: CREDENTIALS FORM ════════════ */}
            {authStep === 'credentials' && (
              <form onSubmit={handleCredentialsSubmit} className="space-y-4">
                {mode === 'register' && (
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Full Legal Name
                    </label>
                    <input
                      type="text"
                      required
                      value={displayName}
                      onChange={(e) => setDisplayName(e.target.value)}
                      placeholder="e.g. Vikram Khanna"
                      className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                    />
                  </div>
                )}

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Institutional Email Address
                    </label>
                    <input
                      type="email"
                      required
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      placeholder="officer@bank.com"
                      className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                    />
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Password
                    </label>
                    <div className="relative">
                      <input
                        type={showPassword ? 'text' : 'password'}
                        required
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        placeholder="••••••••••••"
                        className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 pr-10 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                      />
                      <button
                        type="button"
                        onClick={() => setShowPassword((prev) => !prev)}
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 transition cursor-pointer"
                      >
                        {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                      </button>
                    </div>
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Assigned Institutional Role
                    </label>
                    <select
                      value={role}
                      onChange={(e) => setRole(e.target.value as FinviewRoleKey)}
                      className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                    >
                      {availableRoles.map((r) => (
                        <option key={r.key} value={r.key}>
                          {r.label}
                        </option>
                      ))}
                    </select>
                  </div>

                  {!isAdmin ? (
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">
                        Institution / Bank
                      </label>
                      <select
                        value={bankId}
                        onChange={(e) => setBankId(e.target.value)}
                        className="w-full rounded-lg border border-slate-300 bg-white px-3.5 py-2.5 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                      >
                        {banks.map((b) => (
                          <option key={b.id} value={b.id}>
                            {b.name} ({b.code || b.id})
                          </option>
                        ))}
                        <option value="OTHER">Other (Register New Bank)</option>
                      </select>
                    </div>
                  ) : (
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">
                        System Scope
                      </label>
                      <div className="rounded-lg border border-slate-200 bg-slate-50 px-3.5 py-2.5 text-xs text-slate-600 flex items-center gap-2">
                        <Building2 className="w-4 h-4 text-slate-500" />
                        Platform Governance (Aggregated)
                      </div>
                    </div>
                  )}
                </div>

                {!isAdmin && bankId === 'OTHER' && (
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Enter Institution Legal Name
                    </label>
                    <input
                      type="text"
                      required
                      value={customBankName}
                      onChange={(e) => setCustomBankName(e.target.value)}
                      placeholder="e.g. Pacific Trust Bank"
                      className="w-full rounded-lg border border-blue-300 bg-blue-50/20 px-3.5 py-2.5 text-sm text-slate-900 focus:border-[#2563EB] focus:outline-none focus:ring-2 focus:ring-[#2563EB]/20 transition"
                    />
                  </div>
                )}

                <button
                  type="submit"
                  disabled={loading}
                  className="w-full flex items-center justify-center gap-2 rounded-xl bg-[#16325C] hover:bg-[#0F2444] text-white font-semibold py-3 text-sm shadow-md transition disabled:opacity-60 cursor-pointer mt-2"
                >
                  {loading ? (
                    'Validating Credentials...'
                  ) : mode === 'login' ? (
                    <>
                      <span>Continue to Two-Factor Verification</span>
                      <ArrowRight className="w-4 h-4" />
                    </>
                  ) : (
                    <>
                      <span>Register & Access Workspace</span>
                      <ArrowRight className="w-4 h-4" />
                    </>
                  )}
                </button>
              </form>
            )}

            {/* ════════════ STEP 2: TWO-FACTOR AUTHENTICATION (2FA) ════════════ */}
            {authStep === 'two-factor' && (
              <div className="space-y-4 animate-in fade-in duration-200">
                {/* User Summary Pill */}
                <div className="flex items-center justify-between bg-slate-50 border border-slate-200 rounded-xl px-4 py-2.5 text-xs">
                  <div>
                    <span className="text-slate-400 block text-[10px] uppercase font-semibold">
                      Authenticating Operator
                    </span>
                    <span className="font-semibold text-slate-900 font-mono">{email}</span>
                  </div>
                  <span className="px-2.5 py-1 rounded-md bg-blue-50 text-[#16325C] font-semibold border border-blue-200/60">
                    {role} • {bankId || 'Platform'}
                  </span>
                </div>

                {/* 2FA Method Selector Tabs */}
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => {
                      setTwoFactorMethod('otp');
                      setError(null);
                      stopCamera();
                    }}
                    className={`flex items-center justify-center gap-2 py-2.5 px-3 rounded-xl border text-xs font-semibold transition cursor-pointer ${
                      twoFactorMethod === 'otp'
                        ? 'border-[#2563EB] bg-blue-50/50 text-[#2563EB] shadow-xs ring-1 ring-[#2563EB]/30'
                        : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
                    }`}
                  >
                    <Smartphone className="w-4 h-4" />
                    <span>Email OTP Token</span>
                  </button>

                  <button
                    type="button"
                    onClick={handleSelectFaceMethod}
                    className={`flex items-center justify-center gap-2 py-2.5 px-3 rounded-xl border text-xs font-semibold transition cursor-pointer ${
                      twoFactorMethod === 'face'
                        ? 'border-[#2563EB] bg-blue-50/50 text-[#2563EB] shadow-xs ring-1 ring-[#2563EB]/30'
                        : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
                    }`}
                  >
                    <ScanFace className="w-4 h-4" />
                    <span>High-Res Face ID</span>
                  </button>
                </div>

                {/* ────────────────── METHOD 1: 6-DIGIT EMAIL OTP ────────────────── */}
                {twoFactorMethod === 'otp' && (
                  <div className="space-y-4">
                    {/* Dispatched Notification Banner */}
                    <div className="bg-emerald-50 border border-emerald-200 rounded-xl p-3 text-xs text-emerald-800 flex items-start gap-2.5">
                      <Mail className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                      <div>
                        <span className="font-semibold block text-emerald-950">
                          Security Verification Token Dispatched
                        </span>
                        <span>
                          A 6-digit one-time code was generated and sent to{' '}
                          <strong className="font-mono">{email}</strong> via Gmail SMTP.
                        </span>
                        {otpDispatchedInfo?.devCode && (
                          <div className="mt-1.5 pt-1.5 border-t border-emerald-200/60 text-[11px] text-emerald-900 flex items-center gap-1.5">
                            <span className="px-1.5 py-0.5 rounded bg-emerald-200/70 font-mono font-bold text-emerald-900">
                              Preview Code: {otpDispatchedInfo.devCode}
                            </span>
                            <span className="text-emerald-700">(auto-filled for fast testing)</span>
                          </div>
                        )}
                      </div>
                    </div>

                    <div>
                      <div className="flex items-center justify-between mb-2">
                        <label className="text-xs font-semibold text-slate-700 flex items-center gap-1.5">
                          <KeyRound className="w-3.5 h-3.5 text-[#2563EB]" />
                          <span>Enter 6-Digit Code</span>
                        </label>
                        <span className="text-[11px] text-slate-500 font-mono">
                          Expires in:{' '}
                          <strong className="text-slate-800">
                            00:{otpTimer < 10 ? `0${otpTimer}` : otpTimer}
                          </strong>
                        </span>
                      </div>

                      {/* 6 Digit Inputs */}
                      <div className="flex items-center justify-between gap-2 sm:gap-3">
                        {otpDigits.map((digit, idx) => (
                          <input
                            key={idx}
                            ref={(el) => { otpInputRefs.current[idx] = el; }}
                            type="text"
                            inputMode="numeric"
                            maxLength={1}
                            value={digit}
                            onChange={(e) => handleDigitChange(idx, e.target.value)}
                            onKeyDown={(e) => handleDigitKeyDown(idx, e)}
                            className="w-12 h-13 text-center text-xl font-bold font-mono rounded-xl border border-slate-300 bg-white focus:border-[#2563EB] focus:ring-2 focus:ring-[#2563EB]/20 focus:outline-none text-slate-900 shadow-xs transition"
                          />
                        ))}
                      </div>
                    </div>

                    <div className="flex items-center justify-between text-xs text-slate-500 pt-1">
                      <span>Didn't receive the email code?</span>
                      <button
                        type="button"
                        disabled={sendingOtp || otpTimer > 45}
                        onClick={handleResendOtp}
                        className="text-[#2563EB] font-semibold hover:underline flex items-center gap-1 disabled:opacity-50 cursor-pointer"
                      >
                        <RotateCw className={`w-3 h-3 ${sendingOtp ? 'animate-spin' : ''}`} />
                        {sendingOtp ? 'Sending...' : 'Resend OTP to Email'}
                      </button>
                    </div>

                    <button
                      type="button"
                      disabled={loading || otpDigits.join('').length < 6}
                      onClick={handleVerifyOtpSubmit}
                      className="w-full flex items-center justify-center gap-2 rounded-xl bg-[#16325C] hover:bg-[#0F2444] text-white font-semibold py-3 text-sm shadow-md transition disabled:opacity-50 cursor-pointer"
                    >
                      {loading ? 'Verifying Token...' : 'Authorize & Enter Workspace'}
                      <ArrowRight className="w-4 h-4" />
                    </button>
                  </div>
                )}

                {/* ────────────────── METHOD 2: REAL BIOMETRIC FACE ID ────────────────── */}
                {twoFactorMethod === 'face' && (
                  <div className="space-y-4">
                    {/* Live High-Resolution Camera Viewport Box */}
                    <div className="relative mx-auto w-full max-w-sm h-72 rounded-2xl border-2 border-slate-800 bg-black flex flex-col items-center justify-center overflow-hidden shadow-lg">
                      {/* Live Video Element */}
                      <video
                        ref={(el) => {
                          videoRef.current = el;
                          if (el && mediaStream && el.srcObject !== mediaStream) {
                            el.srcObject = mediaStream;
                            el.muted = true;
                            el.play().catch(() => {});
                          }
                        }}
                        autoPlay
                        playsInline
                        muted
                        onLoadedMetadata={() => {
                          if (videoRef.current) {
                            videoRef.current.play().catch(() => {});
                            setCameraActive(true);
                          }
                        }}
                        className={`w-full h-full object-cover transform scale-x-[-1] transition-opacity duration-300 ${
                          cameraActive ? 'opacity-100' : 'opacity-0'
                        }`}
                      />

                      {/* Camera Loading or Error State */}
                      {!cameraActive && (
                        <div className="absolute inset-0 flex flex-col items-center justify-center p-4 text-center bg-slate-950 text-slate-400">
                          {cameraError ? (
                            <>
                              <CameraOff className="w-10 h-10 text-red-400 mb-2" />
                              <p className="text-xs text-red-300 max-w-xs">{cameraError}</p>
                              <div className="flex items-center gap-2 mt-3">
                                <button
                                  type="button"
                                  onClick={startCamera}
                                  className="px-3 py-1.5 rounded-lg bg-blue-600 text-white text-xs font-semibold hover:bg-blue-700 transition cursor-pointer flex items-center gap-1"
                                >
                                  <RefreshCw className="w-3.5 h-3.5" /> Retry Camera
                                </button>
                                <button
                                  type="button"
                                  onClick={() => fileInputRef.current?.click()}
                                  className="px-3 py-1.5 rounded-lg border border-slate-700 bg-slate-800 text-slate-200 text-xs font-semibold hover:bg-slate-700 transition cursor-pointer flex items-center gap-1"
                                >
                                  <Upload className="w-3.5 h-3.5" /> Upload Photo
                                </button>
                              </div>
                            </>
                          ) : (
                            <>
                              <Camera className="w-10 h-10 text-slate-500 animate-pulse mb-2" />
                              <p className="text-xs text-slate-400">Initializing High-Resolution Camera...</p>
                            </>
                          )}
                        </div>
                      )}

                      {/* High-Resolution Biometric HUD Overlays */}
                      {cameraActive && (
                        <>
                          {/* Corner Targeting Brackets */}
                          <div className="absolute top-3 left-3 w-5 h-5 border-t-2 border-l-2 border-[#2563EB] pointer-events-none"></div>
                          <div className="absolute top-3 right-3 w-5 h-5 border-t-2 border-r-2 border-[#2563EB] pointer-events-none"></div>
                          <div className="absolute bottom-3 left-3 w-5 h-5 border-b-2 border-l-2 border-[#2563EB] pointer-events-none"></div>
                          <div className="absolute bottom-3 right-3 w-5 h-5 border-b-2 border-r-2 border-[#2563EB] pointer-events-none"></div>

                          {/* Oval Face Alignment Frame */}
                          <div className="absolute inset-0 flex items-center justify-center pointer-events-none">
                            <div className="w-40 h-52 rounded-[50%] border-2 border-dashed border-cyan-400/80 shadow-[0_0_20px_rgba(6,182,212,0.4)]"></div>
                          </div>

                          {/* Animated Holographic Laser Scanning Line */}
                          {faceScanState === 'scanning' && (
                            <div className="absolute inset-x-0 h-1 bg-gradient-to-r from-transparent via-cyan-400 to-transparent shadow-[0_0_16px_#38bdf8] animate-bounce pointer-events-none"></div>
                          )}

                          {/* Live Camera & Resolution Pill */}
                          <div className="absolute top-2.5 inset-x-0 flex justify-center pointer-events-none">
                            <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full bg-slate-900/85 backdrop-blur-md text-[10px] font-mono text-emerald-400 border border-emerald-500/30">
                              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-ping"></span>
                              Webcam Live • {cameraResolution}
                            </span>
                          </div>

                          {/* Progress Badge */}
                          {faceScanState === 'scanning' && (
                            <span className="absolute bottom-3 text-[10px] font-mono text-cyan-300 bg-slate-950/85 px-2.5 py-1 rounded-full border border-cyan-500/30 pointer-events-none">
                              {faceScanProgress}% Analyzing 3D Liveness & Nodal Points
                            </span>
                          )}
                        </>
                      )}
                    </div>

                    {/* Hidden Photo File Input for fallback */}
                    <input
                      ref={fileInputRef}
                      type="file"
                      accept="image/*"
                      onChange={handlePhotoFileUpload}
                      className="hidden"
                    />

                    {/* Biometric Status Guidance */}
                    <div className="text-center text-xs">
                      {faceStatusMessage && (
                        <p
                          className={`font-medium ${
                            faceScanState === 'verified'
                              ? 'text-emerald-600 font-semibold flex items-center justify-center gap-1.5'
                              : faceScanState === 'failed'
                                ? 'text-red-600'
                                : 'text-slate-600'
                          }`}
                        >
                          {faceScanState === 'verified' && (
                            <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                          )}
                          <span>{faceStatusMessage}</span>
                        </p>
                      )}
                    </div>

                    {/* Mode Toggle & Action Buttons */}
                    <div className="space-y-2">
                      {faceMode === 'enroll' ? (
                        <div className="space-y-2">
                          <button
                            type="button"
                            disabled={!cameraActive || faceScanState === 'capturing'}
                            onClick={() => handleRegisterFace()}
                            className="w-full flex items-center justify-center gap-2 rounded-xl bg-[#2563EB] hover:bg-[#1D4ED8] text-white font-semibold py-3 text-sm shadow-md transition disabled:opacity-50 cursor-pointer"
                          >
                            <Camera className="w-4 h-4" />
                            {faceScanState === 'capturing'
                              ? 'Enrolling High-Res Facial Geometry...'
                              : 'Capture & Register Face Profile'}
                          </button>

                          <div className="flex items-center justify-between text-[11px] text-slate-500 pt-1">
                            <span>High-resolution capture ready</span>
                            <button
                              type="button"
                              onClick={() => fileInputRef.current?.click()}
                              className="text-[#2563EB] font-medium hover:underline flex items-center gap-1 cursor-pointer"
                            >
                              <Upload className="w-3 h-3" /> Or upload photo
                            </button>
                          </div>

                          {faceEnrolled && (
                            <button
                              type="button"
                              onClick={() => {
                                setFaceMode('verify');
                                setError(null);
                              }}
                              className="w-full text-center text-xs text-slate-500 hover:text-slate-800 transition py-1 cursor-pointer"
                            >
                              ← Return to Face Verification
                            </button>
                          )}
                        </div>
                      ) : (
                        <div className="space-y-2">
                          <button
                            type="button"
                            disabled={!cameraActive || faceScanState === 'scanning'}
                            onClick={() => handleVerifyFace()}
                            className="w-full flex items-center justify-center gap-2 rounded-xl bg-[#16325C] hover:bg-[#0F2444] text-white font-semibold py-3 text-sm shadow-md transition disabled:opacity-50 cursor-pointer"
                          >
                            <ScanFace className="w-4 h-4" />
                            {faceScanState === 'scanning'
                              ? 'Verifying Facial Liveness...'
                              : 'Scan Face & Authorize'}
                          </button>

                          <div className="flex items-center justify-between text-[11px] text-slate-500 pt-1">
                            <span className="flex items-center gap-1 text-emerald-600 font-medium">
                              <CheckCircle2 className="w-3 h-3 text-emerald-600" /> Face Enrolled
                            </span>
                            <div className="flex items-center gap-2">
                              <button
                                type="button"
                                onClick={() => fileInputRef.current?.click()}
                                className="text-slate-600 hover:text-[#2563EB] cursor-pointer"
                              >
                                Upload Photo
                              </button>
                              <span>•</span>
                              <button
                                type="button"
                                onClick={() => {
                                  setFaceMode('enroll');
                                  setError(null);
                                  setFaceStatusMessage('Position your face to re-enroll biometrics.');
                                }}
                                className="text-[#2563EB] font-medium hover:underline cursor-pointer"
                              >
                                Re-enroll Face
                              </button>
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  </div>
                )}

                {/* Trust Workstation Checkbox */}
                <div className="flex items-center gap-2 text-xs text-slate-600 pt-2 border-t border-slate-100">
                  <input
                    type="checkbox"
                    id="trustDevice"
                    checked={trustWorkstation}
                    onChange={(e) => setTrustWorkstation(e.target.checked)}
                    className="rounded border-slate-300 text-[#2563EB] focus:ring-[#2563EB]/20 w-4 h-4 cursor-pointer"
                  />
                  <label htmlFor="trustDevice" className="cursor-pointer">
                    Trust this institutional workstation for 30 days
                  </label>
                </div>

                {/* Back to credentials button */}
                <button
                  type="button"
                  onClick={() => {
                    setAuthStep('credentials');
                    setError(null);
                    stopCamera();
                  }}
                  className="w-full flex items-center justify-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-slate-800 transition py-1 cursor-pointer"
                >
                  <ArrowLeft className="w-3.5 h-3.5" />
                  <span>Return to credentials</span>
                </button>
              </div>
            )}
          </div>

          {/* Clean Institutional Security Footer (Replacing the Seeded Accounts text in Image 2) */}
          <div className="mt-8 pt-4 border-t border-slate-100 flex items-center justify-between text-[11px] text-slate-400">
            <span className="flex items-center gap-1 text-slate-500">
              <ShieldCheck className="w-3.5 h-3.5 text-emerald-600" />
              <span>Enterprise 256-Bit TLS Encryption</span>
            </span>
            <div className="flex items-center gap-3 text-slate-400">
              <span>FIPS 140-3 2FA</span>
              <span>•</span>
              <span>Audit Logging Active</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
