"""Regression tests for the shared item text translation contract."""

import copy
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

import yaml
import generate_client_translations as generator


class ClientTranslationsTest(unittest.TestCase):
    def example(self):
        return {"example": {
            "fallback_name": "Example",
            "lore": ["Mode: {mode}; {hits}/{hits}", "{features}", "Epic"],
            "dynamic_text": {"mode": "Mode {first}/{second}"},
            "features": {"bonus": "&cBonus: {amount}%"},
        }}

    def test_new_item_sections_need_no_item_specific_generator_code(self):
        result = generator.generate_language(self.example())
        self.assertEqual("Mode: %2$s; %1$s/%1$s", result["item.pepeforge.example.lore.1"])
        self.assertEqual("Mode %1$s/%2$s", result["item.pepeforge.example.dynamic.mode"])
        self.assertEqual("Bonus: %s%%", result["item.pepeforge.example.feature.bonus"])
        self.assertEqual(["mode", "hits", "hits"], generator.placeholder_names(self.example()["example"]["lore"][0]))

    def test_translations_may_reorder_placeholders_with_positional_arguments(self):
        english = generator.client_text("{first} then {second}")
        reordered = generator.client_text("{second} after {first}")
        self.assertEqual("%1$s then %2$s", english)
        self.assertEqual("%2$s after %1$s", reordered)
        self.assertEqual("%s only", generator.client_text("{first} only"))

    def test_invalid_section_and_value_are_rejected(self):
        for section in ("dynamic_text", "features"):
            for invalid in ([], None, {"bad-key": "Value"}, {"key": 123}):
                with self.subTest(section=section, value=invalid):
                    items = self.example()
                    items["example"][section] = invalid
                    with self.assertRaises(ValueError):
                        generator.generate_language(items)

    def test_crimson_semantic_keys_and_required_sections_remain_supported(self):
        items = generator.load_language(generator.LANG_DIR / "en_us.yml")
        crimson = {"crimson_sword": items["crimson_sword"]}
        result = generator.generate_language(crimson)
        base = "item.pepeforge.crimson_sword"
        self.assertIn(base + ".lore.level", result)
        self.assertIn(base + ".lore.rarity", result)
        self.assertEqual("[Lv. %s]", result[base + ".dynamic.level_suffix"])
        self.assertNotIn(base + ".lore.6", result)
        for section in ("dynamic_text", "features"):
            malformed = copy.deepcopy(crimson)
            malformed["crimson_sword"][section] = {}
            with self.assertRaises(ValueError):
                generator.generate_language(malformed)

    def test_canonical_item_ids_follow_item_ids_all(self):
        with tempfile.TemporaryDirectory() as directory:
            source = Path(directory) / "ItemIds.java"
            source.write_text(
                'public static final String FIRST = "first";\n'
                'public static final String UNUSED = "unused";\n'
                'public static final String SECOND = "second";\n'
                'public static final java.util.List<String> ALL = List.of(FIRST, SECOND);\n',
                encoding="utf-8",
            )
            with patch.object(generator, "ITEM_IDS_SOURCE", source):
                self.assertEqual({"first", "second"}, generator.canonical_item_ids())

    def test_check_validates_generic_section_key_sets_and_placeholder_sets(self):
        for section in ("dynamic_text", "features"):
            for problem in ("missing_key", "placeholder_set"):
                with self.subTest(section=section, problem=problem), tempfile.TemporaryDirectory() as directory:
                    root = Path(directory)
                    lang_dir = root / "lang"
                    output_dir = root / "output"
                    lang_dir.mkdir()
                    output_dir.mkdir()
                    english = self.example()
                    english["example"][section] = {"entry": "{first}/{second}"}
                    polish = copy.deepcopy(english)
                    if problem == "missing_key":
                        polish["example"][section] = {}
                    else:
                        polish["example"][section]["entry"] = "{first}/{first}"
                    for locale, items in (("en_us", english), ("pl_pl", polish)):
                        (lang_dir / f"{locale}.yml").write_text(yaml.safe_dump({"items": items}), encoding="utf-8")
                        (output_dir / f"{locale}.json").write_text(json.dumps(generator.generate_language(items)), encoding="utf-8")
                    with patch.object(generator, "LANG_DIR", lang_dir), patch.object(generator, "OUTPUT_DIR", output_dir), \
                            patch.object(generator, "canonical_item_ids", return_value={"example"}), \
                            patch("sys.argv", ["generate_client_translations.py", "--check"]):
                        expected = "translation key mismatch" if problem == "missing_key" else "Placeholder mismatch"
                        with self.assertRaisesRegex(ValueError, expected):
                            generator.main()


if __name__ == "__main__":
    unittest.main()
