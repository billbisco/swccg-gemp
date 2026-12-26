#!/usr/bin/env python3
"""Tests of bin/map_card_names_to_ids: python3 tools/test_map_card_names.py"""
import importlib.machinery
import importlib.util
import pathlib
import unittest

SCRIPT = str(pathlib.Path(__file__).resolve().parent.parent / "bin" / "map_card_names_to_ids")
loader = importlib.machinery.SourceFileLoader("map_card_names", SCRIPT)
mapper = importlib.util.module_from_spec(importlib.util.spec_from_loader("map_card_names", loader))
loader.exec_module(mapper)


def card(card_id, title, side="LIGHT", category="CHARACTER"):
    return {"cardId": card_id, "title": title, "slug": mapper.slugify(title), "slugWithSetName": mapper.slugify(title) + "-set", "side": side, "cardCategory": category}


# newest first, so that the order of the file can't give the right answer by chance
CARDS = [card("2210_101", "Han Solo"), card("1210_101", "Han Solo"), card("1110_4", "Han Solo"), card("702_213037", "Han Solo"), card("213_37", "Han Solo"),
         card("15_1", "Han Solo"), card("51_11", "Han Solo"), card("102_3", "Han Solo"), card("1_11", "Han Solo"),
         card("1283_15", "Aayla Secura"), card("200_1", "Aayla Secura"), card("10_1", "Aayla Secura (Foil)"),
         card("13_8", "Battle Plan", category="DEFENSIVE_SHIELD"), card("208_9", "Battle Plan", category="EFFECT"),
         card("13_9", "Weapon Of A Sith", category="DEFENSIVE_SHIELD"),
         card("8_68", "Endor", category="LOCATION"), card("8_157", "Endor", "DARK", "LOCATION"), card("7_10_BACK", "Endor", category="LOCATION"), card("7_10", "Endor", category="LOCATION")]


class MapCardNames(unittest.TestCase):
    def ids(self, name, **kwargs):
        return [found["cardId"] for found in mapper.Cards(CARDS, **kwargs).find(name)]

    def test_a_plain_name_is_the_original_printing(self):
        self.assertEqual(self.ids("Han Solo"), ["1_11", "102_3", "213_37", "1110_4", "1210_101", "2210_101", "15_1", "51_11", "702_213037"])

    def test_a_card_that_only_the_players_committee_made_is_not_taken_from_a_reprint(self):
        self.assertEqual(self.ids("Aayla Secura")[0], "200_1")

    def test_v_is_a_virtual_card_of_the_era_that_was_asked_for(self):
        self.assertEqual(self.ids("Han Solo (V)")[0], "213_37")
        self.assertEqual(self.ids("han solo (v)", era="original")[0], "1110_4")
        self.assertEqual(self.ids("Han Solo (V)", era="legacy")[0], "1210_101")
        self.assertNotIn("1_11", self.ids("Han Solo (V)"))
        self.assertEqual(self.ids("Han Solo", era="legacy")[0], "1_11")

    def test_shields_only_when_nothing_else_has_the_name(self):
        self.assertEqual(self.ids("Battle Plan"), ["208_9", "13_8"])
        self.assertEqual(self.ids("Weapon Of A Sith"), ["13_9"])

    def test_sides(self):
        self.assertEqual(self.ids("Endor", side="DARK"), ["8_157"])
        self.assertEqual(self.ids("Endor", side="LIGHT"), ["7_10", "7_10_BACK", "8_68"])

    def test_a_card_id_is_taken_as_it_is(self):
        self.assertEqual(self.ids(" 15_1 "), ["15_1"])

    def test_lists_and_log(self):
        cards = mapper.Cards(CARDS)
        self.assertEqual(mapper.map_rows([["Aayla Secura", ""], ["", ""], ["Nobody"]], cards)[0], ["200_1"])
        result, log = mapper.map_rows([["Endor", "Han Solo (V)"], ["Nobody", ""], ["Weapon Of A Sith", "Nobody"]], cards)
        self.assertEqual(result, [["7_10", "213_37"], ["13_9"]])
        self.assertEqual([(m["row"], m["column"]) for m in log["missing_cards"]], [(2, 1), (3, 2)])
        self.assertEqual(log["warnings"][0]["message"], "4 printings on both sides of the Force, chosen: 7_10")
        self.assertEqual((log["non_empty_cells"], log["successful_matches"], log["success_rate"]), (5, 3, "60.00%"))


if __name__ == "__main__":
    unittest.main()
