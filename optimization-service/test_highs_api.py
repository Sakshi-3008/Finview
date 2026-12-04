import highspy
from highspy import Highs, HighsStatus, HighsModelStatus, ObjSense
import math

def test_highs():
    h = Highs()
    print("Highs methods:", [m for m in dir(h) if not m.startswith('_')])
    
    # Try addCol / addVars / addRow
    print("Testing simple LP construction...")
    h.setOptionValue("output_flag", False)
    
    # addCol / addVar / addVars
    # Let's see what methods exist
    methods = [m for m in dir(h) if 'Col' in m or 'Var' in m or 'Row' in m or 'Sense' in m]
    print("Relevant methods:", methods)

test_highs()
