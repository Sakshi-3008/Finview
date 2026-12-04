import React from "react";

export function Badge({ children, variant = "neutral", size = "md", icon: Icon }) {
  const variantClass = `badge-${variant}`;
  const sizeClass = `badge-${size}`;

  return (
    <span className={`badge ${variantClass} ${sizeClass}`}>
      {Icon && <Icon className="badge-icon" size={size === "sm" ? 12 : 14} />}
      <span>{children}</span>
    </span>
  );
}

export function RiskBadge({ level }) {
  const normalized = (level || "").toLowerCase();
  if (normalized === "low") {
    return <Badge variant="success">Low Risk</Badge>;
  }
  if (normalized === "medium") {
    return <Badge variant="warning">Medium Risk</Badge>;
  }
  if (normalized === "high") {
    return <Badge variant="danger">High Risk</Badge>;
  }
  return <Badge variant="neutral">{level || "Unknown"}</Badge>;
}

export function StatusBadge({ status }) {
  const normalized = (status || "").toUpperCase();
  if (normalized === "CONFIRMED" || normalized === "COMPLETED" || normalized === "OPERATIONAL" || normalized === "FEASIBLE") {
    return <Badge variant="success">{status}</Badge>;
  }
  if (normalized === "PROCESSING" || normalized === "OPTIMIZED_FEASIBLE") {
    return <Badge variant="info">{status === "OPTIMIZED_FEASIBLE" ? "Optimized" : status}</Badge>;
  }
  if (normalized === "DELAYED" || normalized === "UNDER_REVIEW") {
    return <Badge variant="warning">{status === "UNDER_REVIEW" ? "Under Review" : status}</Badge>;
  }
  if (normalized === "FAILED" || normalized === "INFEASIBLE") {
    return <Badge variant="danger">{status}</Badge>;
  }
  return <Badge variant="neutral">{status || "Pending"}</Badge>;
}
