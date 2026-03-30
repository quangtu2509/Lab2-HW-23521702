from flask import Flask, request, jsonify
from transformers import AutoTokenizer, AutoModelForSequenceClassification
import torch

app = Flask(__name__)

# Load model
model_name = "wonrax/phobert-base-vietnamese-sentiment"
tokenizer = AutoTokenizer.from_pretrained(model_name)
model = AutoModelForSequenceClassification.from_pretrained(model_name)

def predict_sentiment(text):
    inputs = tokenizer(text, return_tensors="pt", truncation=True, padding=True)
    outputs = model(**inputs)
    logits = outputs.logits

    predicted_class_id = torch.argmax(logits, dim=1).item()

    if predicted_class_id == 1:
        return "positive"
    else:
        return "negative"

@app.route("/predict", methods=["POST"])
def predict():
    data = request.json
    text = data.get("text", "")

    result = predict_sentiment(text)

    return jsonify({
        "sentiment": result
    })

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)