import os
import onnx
from onnx import helper, TensorProto

# Create a simple model that takes an input tensor of shape [1,8] and outputs zeros
input_tensor = helper.make_tensor_value_info('float_input', TensorProto.FLOAT, ['batch', 8])
output_tensor = helper.make_tensor_value_info('output', TensorProto.FLOAT, ['batch', 1])

# Create a constant node that outputs zeros
zero_const = helper.make_tensor('zero_const', TensorProto.FLOAT, [1, 1], [0.0])
node = helper.make_node('Constant', inputs=[], outputs=['output'], value=zero_const)

graph = helper.make_graph([node], 'dummy_graph', [input_tensor], [output_tensor])
model = helper.make_model(graph, producer_name='dummy_generator')

# Save model to resources directory
model_dir = os.path.join(os.path.dirname(__file__), '..', 'backend', 'src', 'main', 'resources', 'models')
os.makedirs(model_dir, exist_ok=True)
model_path = os.path.join(model_dir, 'xgboost_scam_model.onnx')
onnx.save(model, model_path)
print(f'Dummy ONNX model saved to {model_path}')
