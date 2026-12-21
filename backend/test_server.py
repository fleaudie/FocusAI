import unittest
from unittest.mock import patch
from server import validate, validate_result, rank, validate_advice, validate_advice_result, advise
import json
import io

PAYLOAD = {"schemaVersion": 1, "intent": "Study Kotlin", "availableMinutes": 120,
           "tasks": [{"id": "a", "title": "Coroutines", "minutes": 25, "priority": "HIGH"},
                     {"id": "b", "title": "Room", "minutes": 40, "priority": "NORMAL"}]}

class ProxyTests(unittest.TestCase):
    def test_valid_request(self):
        self.assertEqual(validate(PAYLOAD), {"a", "b"})

    def test_reject_duplicate(self):
        with self.assertRaises(ValueError):
            validate(dict(PAYLOAD, tasks=[PAYLOAD["tasks"][0]] * 2))

    def test_reject_invalid_duration(self):
        with self.assertRaises(ValueError):
            validate(dict(PAYLOAD, tasks=[dict(PAYLOAD["tasks"][0], minutes=0)]))

    def test_reject_hallucinated_ids(self):
        with self.assertRaises(ValueError):
            validate_result({"orderedIds":["a","unknown"], "reason":"x"}, {"a","b"})

    def test_reject_duplicate_result(self):
        with self.assertRaises(ValueError):
            validate_result({"orderedIds":["a","a"], "reason":"x"}, {"a","b"})

    def test_advice_reject_duplicate(self):
        with self.assertRaises(ValueError):
            validate_advice_result({"items": ["one", "one"]})

    def test_advice_valid(self):
        validate_advice({"schemaVersion": 1, "operation": "advice", "kind": "REVIEW", "context": "Completed 3 tasks"})
        self.assertEqual(validate_advice_result({"items": ["Review priority"]})["items"], ["Review priority"])

    @patch("server.urllib.request.build_opener")
    def test_provider_response(self, opener):
        opener.return_value.open.return_value = io.BytesIO(json.dumps({"message":{"content":json.dumps({
            "orderedIds":["b","a"], "reason":"Work on Room first."})}}).encode())
        self.assertEqual(rank(PAYLOAD)["orderedIds"], ["b","a"])
        request = json.loads(opener.return_value.open.call_args.args[0].data)
        self.assertEqual(request["format"]["properties"]["orderedIds"]["items"]["enum"], ["a", "b"])
        self.assertEqual(request["format"]["properties"]["orderedIds"]["minItems"], 2)
        self.assertFalse(request["format"]["additionalProperties"])

    @patch("server.urllib.request.build_opener")
    def test_advice_structured_output(self, opener):
        payload = {"schemaVersion": 1, "operation": "advice", "kind": "BREAKDOWN", "context": "Implement Room"}
        opener.return_value.open.return_value = io.BytesIO(json.dumps({"message": {
            "content": json.dumps({"items": ["Create entities", "Define DAOs"]})
        }}).encode())
        self.assertEqual(advise(payload), {"schemaVersion": 1, "items": ["Create entities", "Define DAOs"]})
        request = json.loads(opener.return_value.open.call_args.args[0].data)
        self.assertEqual(request["format"]["required"], ["items"])
        self.assertEqual(request["format"]["properties"]["items"]["maxItems"], 5)
        self.assertFalse(request["format"]["additionalProperties"])

    def test_advice_rejects_non_strings_and_blank_items(self):
        for result in ({"items": [1]}, {"items": [" "]}, {"items": ["x" * 201]}):
            with self.subTest(result=result):
                with self.assertRaises(ValueError):
                    validate_advice_result(result)

    @patch("server.urllib.request.build_opener")
    def test_reject_overlarge_model_response(self, opener):
        opener.return_value.open.return_value = io.BytesIO(b"x" * (256 * 1024 + 1))
        with self.assertRaises(ValueError):
            rank(PAYLOAD)

if __name__ == "__main__":
    unittest.main()
