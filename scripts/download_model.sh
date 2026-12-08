#!/usr/bin/env bash
# Downloads the multilingual-e5-small embedding model (ONNX, int8 quantized) from Hugging Face.
# License: MIT (https://huggingface.co/intfloat/multilingual-e5-small)
set -euo pipefail
cd "$(dirname "$0")/.."
DIR=models/multilingual-e5-small
BASE=https://huggingface.co/Xenova/multilingual-e5-small/resolve/main
mkdir -p "$DIR"
[ -f "$DIR/model.onnx" ]     || curl -fL --progress-bar -o "$DIR/model.onnx" "$BASE/onnx/model_quantized.onnx"
[ -f "$DIR/tokenizer.json" ] || curl -fL --progress-bar -o "$DIR/tokenizer.json" "$BASE/tokenizer.json"
echo "Model ready in $DIR"
