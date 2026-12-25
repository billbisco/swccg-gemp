package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * A Virtual slip covers only a part of its host card. The parts that stay uncovered (set icon, lore, and the
 * characteristics that the lore, title or picture gives) belong to the Virtual card too (docs/legacy-versions.md).
 */
public class VirtualHostCardTests {
    private static final Set<Icon> SET_ICONS = EnumSet.of(Icon.A_NEW_HOPE, Icon.HOTH, Icon.DAGOBAH, Icon.CLOUD_CITY,
            Icon.JABBAS_PALACE, Icon.SPECIAL_EDITION, Icon.ENDOR, Icon.DEATH_STAR_II, Icon.REFLECTIONS_II,
            Icon.REFLECTIONS_III, Icon.TATOOINE, Icon.CORUSCANT, Icon.THEED_PALACE, Icon.PREMIUM, Icon.EPISODE_I);

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void loadLibrary() {
        library = new SwccgCardBlueprintLibrary();
    }

    private static SwccgCardBlueprint card(String id) {
        SwccgCardBlueprint blueprint = id.endsWith("_BACK")
                ? library.getSwccgoCardBlueprintBack(id.substring(0, id.length() - "_BACK".length()))
                : library.getSwccgoCardBlueprint(id);
        assertTrue(id, blueprint != null);
        return blueprint;
    }

    private static void assertSetIcons(Set<Icon> expected, String... ids) {
        for (String id : ids) {
            Set<Icon> actual = EnumSet.noneOf(Icon.class);
            for (Icon icon : SET_ICONS) {
                if (card(id).hasIcon(icon)) {
                    actual.add(icon);
                }
            }
            assertEquals(id, expected, actual);
        }
    }

    private static void assertHostLore(String host, String... ids) {
        for (String id : ids) {
            assertEquals(id, card(host).getLore(), card(id).getLore());
        }
    }

    private static void assertKeyword(Keyword keyword, String... ids) {
        for (String id : ids) {
            assertTrue(id + " " + keyword, card(id).hasKeyword(keyword));
        }
    }

    private static void assertSpecies(Species species, String... ids) {
        for (String id : ids) {
            assertEquals(id, species, card(id).getSpecies());
        }
    }

    @Test
    public void VirtualCardsKeepTheSetIconsOfTheirHostCards() {
        assertSetIcons(EnumSet.of(Icon.REFLECTIONS_III, Icon.EPISODE_I),
                "601_35", "1281_41", "1282_20", "2282_20", "2282_1020", "2282_2020");
        assertSetIcons(EnumSet.of(Icon.PREMIUM),
                "1103_40", "1103_40o", "1103_47", "1103_47o", "1112_32", "1210_36", "1273_9", "1281_4", "1281_25", "1282_21", "1283_16", "1283_21", "2210_36",
                "2210_1036", "2210_2036", "2273_9", "2281_4", "2281_25", "2281_1004", "2281_1025", "2281_2004", "2281_2025", "2283_21");
        assertSetIcons(EnumSet.of(Icon.SPECIAL_EDITION),
                "1104_9", "1104_12", "1106_24", "1106_24o", "1106_34", "1106_34o", "1111_9", "1210_99", "1272_11", "1273_39", "1273_40", "1273_41", "1274_20",
                "1281_2", "1281_28", "1282_12", "1283_2", "1283_8", "1283_12", "1283_13", "1283_17", "1283_19", "1283_27", "2210_99", "2210_1099", "2210_2099",
                "2273_41", "2273_1041", "2274_20", "2274_1020", "2274_2020", "2281_2", "2281_28", "2281_1002", "2281_1028", "2281_2002", "2282_12", "2282_1012", "2282_2012",
                "2283_12");
        assertSetIcons(EnumSet.of(Icon.HOTH),
                "1104_39", "1104_39o", "1220_39", "1273_14", "1273_22", "1273_30", "1273_32", "1274_21", "1281_10", "1282_28", "1283_1", "1283_23", "2273_14",
                "2273_30", "2273_32", "2273_1014", "2273_1022", "2273_1030", "2273_1032", "2273_2014", "2273_2022", "2273_2030", "2273_2032", "2273_3022", "2281_10");
        assertSetIcons(EnumSet.of(Icon.A_NEW_HOPE),
                "1104_41", "1273_23", "1274_9", "1281_12", "1281_29", "1281_36", "1281_48", "1291_4", "2273_23", "2273_1023", "2273_2023", "2281_29", "2281_36",
                "2281_1012", "2281_1029", "2281_1036", "2281_2012", "2281_2029", "2281_2036", "2281_3012", "2281_3029");
        assertSetIcons(EnumSet.of(Icon.ENDOR),
                "1104_45", "1104_45o");
        assertSetIcons(EnumSet.of(Icon.DAGOBAH),
                "1111_23", "1272_2", "1273_34", "1281_35", "1281_37", "1281_45", "1282_11", "1282_23", "1283_10", "2273_34", "2273_1034", "2273_2034", "2281_35",
                "2281_37", "2281_45", "2281_1035", "2281_1037", "2281_2035", "2281_2037", "2281_3037", "2281_4037", "2282_11", "2282_23", "2282_1011", "2282_1023", "2282_2011",
                "2282_2023", "2282_3023");
        assertSetIcons(EnumSet.of(Icon.CLOUD_CITY),
                "1113_2", "1273_26", "1274_18", "1281_19", "1281_26", "1281_27", "1281_39", "1281_40", "1283_4", "1283_9", "1283_18", "1283_20", "1283_28",
                "2273_26", "2273_1026", "2273_2026", "2274_18", "2281_26", "2281_27", "2281_1026", "2281_2026", "2283_9");
        assertSetIcons(EnumSet.of(Icon.JABBAS_PALACE),
                "1113_18", "1230_50", "1273_18", "1281_8", "1281_15", "1281_16", "1281_22", "1281_46", "1282_17", "1282_19", "1282_25", "1282_26", "1291_46",
                "1291_74", "2281_8", "2281_15", "2281_16", "2281_46", "2281_1008", "2281_1015", "2281_1016", "2281_1046", "2281_2008", "2281_2015", "2281_2016", "2281_2046",
                "2281_3046", "2282_19", "2282_26", "2282_1019", "2282_1025", "2282_1026", "2282_2019", "2282_2025", "2282_2026", "2282_3025");
        assertSetIcons(EnumSet.of(Icon.DEATH_STAR_II, Icon.EPISODE_I),
                "1115_2", "1273_13", "2273_13", "2273_1013");
        assertSetIcons(EnumSet.of(Icon.JABBAS_PALACE, Icon.EPISODE_I),
                "1116_37", "1282_13", "2282_13");
        assertSetIcons(EnumSet.of(Icon.TATOOINE, Icon.EPISODE_I),
                "1116_67", "1240_102", "1281_1", "1282_24", "1283_11", "1291_17", "1291_58", "2240_2055", "2281_1", "2281_1001", "2281_2001");
        assertSetIcons(EnumSet.of(Icon.THEED_PALACE, Icon.EPISODE_I),
                "1240_50", "1273_3", "1291_29", "1291_29_BACK");
        assertSetIcons(EnumSet.of(Icon.TATOOINE),
                "1240_55", "1273_36", "1281_6", "1291_13", "2240_1055", "2273_36", "2273_1036", "2281_6", "2281_1006", "2281_2006");
        assertSetIcons(EnumSet.of(Icon.EPISODE_I),
                "1250_8", "1250_79", "1291_14", "2250_8", "2250_79", "2250_1079", "2250_2079");
        assertSetIcons(EnumSet.of(Icon.CORUSCANT, Icon.EPISODE_I),
                "1263_4", "1281_30", "1283_14", "1291_5", "2281_30", "2281_30ai", "2281_1030", "2281_1030ai", "2281_2030");
        assertSetIcons(EnumSet.of(Icon.A_NEW_HOPE, Icon.EPISODE_I),
                "1272_18", "1291_19", "2272_18", "2272_1018", "2291_1019", "2291_2019", "2291_3019");
        assertSetIcons(EnumSet.of(Icon.DAGOBAH, Icon.EPISODE_I),
                "1273_6", "2273_6");
        assertSetIcons(EnumSet.of(Icon.SPECIAL_EDITION, Icon.EPISODE_I),
                "1273_17", "2273_17");
        assertSetIcons(EnumSet.of(Icon.REFLECTIONS_II),
                "1273_21", "1274_16");
        assertSetIcons(EnumSet.of(Icon.DEATH_STAR_II),
                "1273_28", "1273_29", "1281_33", "1282_15", "1291_47", "2281_33", "2281_1033", "2281_2033", "2282_15", "2282_1015", "2282_2015");
        assertSetIcons(EnumSet.of(Icon.REFLECTIONS_III),
                "1273_31", "1281_13", "2281_13");
        assertSetIcons(EnumSet.of(Icon.DEATH_STAR_II, Icon.TATOOINE),
                "1281_11", "2281_11", "2281_1011", "2281_2011");
        assertSetIcons(EnumSet.of(Icon.CORUSCANT),
                "1291_9", "1291_52", "2291_9", "2291_1009", "2291_2009");
        assertSetIcons(EnumSet.of(Icon.THEED_PALACE),
                "1291_69", "1291_69_BACK", "2291_69", "2291_69_BACK", "2291_1069", "2291_1069_BACK", "2291_2069", "2291_2069_BACK");
    }

    @Test
    public void VirtualCardsKeepTheLoreOfTheirHostCards() {
        assertHostLore("1_5", "1102_3");
        assertHostLore("1_53", "601_48", "1102_12");
        assertHostLore("1_178", "1102_33", "1210_10");
        assertHostLore("1_302", "1210_77");
        assertHostLore("2_32", "1103_8");
        assertHostLore("2_79", "1115_19", "1210_172");
        assertHostLore("2_122", "1104_41");
        assertHostLore("3_41", "1104_4", "1220_142");
        assertHostLore("3_100", "1104_34", "1104_34o");
        assertHostLore("4_97", "1114_22", "1220_7");
        assertHostLore("4_100", "1220_10", "2220_10", "2220_1010", "2220_2010");
        assertHostLore("5_5", "1115_15", "1220_94");
        assertHostLore("5_15", "1106_1", "1220_110");
        assertHostLore("5_71", "1106_21", "1220_155");
        assertHostLore("5_97", "1106_33", "1220_11");
        assertHostLore("6_4", "1230_64");
        assertHostLore("6_140", "1281_8", "2281_8", "2281_1008", "2281_2008");
        assertHostLore("7_202", "1104_47", "1220_16");
        assertHostLore("8_125", "1109_37", "1230_33");
        assertHostLore("8_143", "1109_36", "1230_44");
        assertHostLore("9_131", "1261_38");
        assertHostLore("11_65", "1116_67");
        assertHostLore("102_10", "1103_40");
        for (String id : new String[]{"1112_38", "1112_38o"}) {
            assertTrue(id, card(id).getLore().startsWith("Spy. Ordered to kill Luke Skywalker."));
        }
        assertTrue(card("1104_20").getLore().contains("tamed and trained"));
        assertTrue(card("1220_103").getLore().contains("tamed and trained"));
    }

    @Test
    public void VirtualCardsHaveNoLoreWhereTheirCardPrintsNone() {
        for (String id : new String[]{"1112_13", "1200_11", "1281_12", "2281_1012", "2281_2012", "2281_3012"}) {
            assertNull(id, card(id).getLore());
        }
    }

    @Test
    public void VirtualCardsKeepTheKeywordsOfTheirHostCards() {
        assertKeyword(Keyword.ADMIRAL, "1114_26", "1240_5");
        assertKeyword(Keyword.ASSASSIN, "1105_34", "1220_10", "2220_10", "2220_1010", "2220_2010");
        assertKeyword(Keyword.BOUNTY, "1106_48", "1220_50", "2220_50");
        assertKeyword(Keyword.CAPTAIN, "1114_20", "1230_3", "2230_1003", "2230_2003", "2230_3003");
        assertKeyword(Keyword.COMMANDER, "1109_29", "1230_4");
        assertKeyword(Keyword.DEATH_SQUADRON, "1104_48", "1104_48o", "1114_17", "1220_1", "1220_77");
        assertKeyword(Keyword.DEJARIK, "1102_42", "1210_46");
        assertKeyword(Keyword.FEMALE, "1104_22", "1106_17", "1106_17o", "1112_24", "1115_5", "1210_87", "1220_97", "1220_105", "1250_2", "2220_97", "2220_1097", "2220_3097", "2250_2",
                "2250_2ai", "2250_1002", "2250_1002ai", "2250_2002", "2250_2002ai");
        assertKeyword(Keyword.GAMBLER, "1116_67");
        assertKeyword(Keyword.GENERAL, "1110_14", "1220_17");
        assertKeyword(Keyword.HOLOGRAM, "1102_42", "1210_46");
        assertKeyword(Keyword.LEADER, "1103_40", "1103_40o", "1106_17", "1106_17o", "1220_5", "1220_97", "1230_13", "2220_97", "2220_1097", "2220_3097", "2230_13");
        assertKeyword(Keyword.SCOUT, "1104_20", "1220_103");
        assertKeyword(Keyword.SENATOR, "1106_17", "1106_17o", "1220_97", "2220_97", "2220_1097", "2220_3097");
        assertKeyword(Keyword.SPY, "1104_24", "1104_43", "1112_38", "1112_38o", "1220_15", "1220_106");
        assertKeyword(Keyword.TRANSPORT_SHIP, "1115_36", "1240_110");
        for (String id : new String[]{"601_48", "1102_12"}) {
            assertTrue(id, card(id).hasKeyword(Keyword.DEJARIK));
            assertFalse(id, card(id).hasKeyword(Keyword.HOLOGRAM));
        }
    }

    @Test
    public void VirtualCardsKeepTheSpeciesAndPersonasOfTheirHostCards() {
        assertSpecies(Species.ALDERAANIAN, "1106_17", "1106_17o", "1220_97", "2220_97", "2220_1097", "2220_3097");
        assertSpecies(Species.BARAGWIN, "1108_35", "1230_7", "2230_7");
        assertSpecies(Species.CORELLIAN, "1104_17", "1105_34", "1108_41", "1110_4", "1110_4o", "1210_101", "1220_10", "1220_100", "1230_15", "1273_2", "2210_101", "2210_1101", "2210_2101",
                "2220_10", "2220_1010", "2220_2010", "2273_2", "2273_1002", "2273_2002");
        assertSpecies(Species.NEIMOIDIAN, "1112_31");
        assertSpecies(Species.NIMBANEL, "1107_10", "1107_10o", "1107_10o1", "1230_82");
        assertSpecies(Species.TWILEK, "1115_39", "1230_2", "2230_1002", "2230_2002", "2230_3002");
        assertSpecies(Species.WHIPHID, "1108_40", "1108_40o", "1230_9");
        for (String id : new String[]{"601_83", "2273_1004", "2273_2004", "2273_3004"}) {
            assertTrue(id, card(id).hasPersona(Persona.GARINDAN));
        }
    }

    @Test
    public void BanthaHerdSlipKeepsTheTwoDotsOfItsHostCard() {
        assertEquals(Uniqueness.RESTRICTED_2, card("7_221").getUniqueness());
        assertEquals(Uniqueness.RESTRICTED_2, card("1108_27").getUniqueness());
        assertEquals(Uniqueness.RESTRICTED_2, card("1108_27o").getUniqueness());
    }

    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MottiIsALeaderSoImperialCommanderDoesNotAddToHisForfeit() {
        var scn = scenario(Map.of(), Map.of("commander", "2_91", "motti", "1103_40", "tarkin", "1103_47", "trooper", "1_194"));
        var motti = scn.GetDSCard("motti");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, motti, trooper);
        int mottiForfeit = scn.GetForfeit(motti);
        int trooperForfeit = scn.GetForfeit(trooper);
        scn.MoveCardsToLocation(site, scn.GetDSCard("commander"));
        assertEquals(mottiForfeit, scn.GetForfeit(motti));
        assertEquals(trooperForfeit + 1, scn.GetForfeit(trooper));
    }

    @Test
    public void PrincessLeiaIsALeaderSoRebelCommanderDoesNotAddToHerForfeit() {
        var scn = scenario(Map.of("commander", "2_17", "leia", "1106_17", "trooper", "1_28"), Map.of());
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, trooper);
        int leiaForfeit = scn.GetForfeit(leia);
        int trooperForfeit = scn.GetForfeit(trooper);
        scn.MoveCardsToLocation(site, scn.GetLSCard("commander"));
        assertEquals(leiaForfeit, scn.GetForfeit(leia));
        assertEquals(trooperForfeit + 1, scn.GetForfeit(trooper));
    }

    @Test
    public void SecurityPrecautionsIsAnEndorEffectThatMobilizationPointsMayTakeIntoHand() {
        var scn = scenario(Map.of(), Map.of("points", "12_144", "precautions", "1104_45"));
        var points = scn.GetDSCard("points");
        var precautions = scn.GetDSCard("precautions");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(points);
        scn.MoveCardsToBottomOfDSReserveDeck(precautions);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(points, "Take Effect into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(precautions);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, precautions.getZone());
    }
}
