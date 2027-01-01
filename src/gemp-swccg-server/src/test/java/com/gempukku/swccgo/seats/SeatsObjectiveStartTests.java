package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Every Objective puts the same cards on table in each seat of a bigger game as in a game for two: docs/multiplayer-study/objectives.md. */
public class SeatsObjectiveStartTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    // Objective : side of the Force : cards for its deck
    private static final String[] OBJECTIVES = {
            "7_135:L:1_122",
            "7_136:L:EVERYTHING",
            "7_137:L:1_121,7_119,7_121,7_122",
            "7_138:L:4_84",
            "7_139:L:7_118,1_17,1_124,1_136,1_139,1_123,1_46,1_97,1_62,7_117,9_58,1_135,4_48,1_71,1_109,102_3",
            "7_296:D:6_162,1_291,5_169,6_165,6_119,5_177,1_194,6_149,1_295,5_115,5_91,6_110,5_165,1_305,5_107,5_166,5_172",
            "7_297:D:4_161,4_135,4_163,5_129,10_51,15_160,9_176",
            "7_298:D:1_282,7_281,7_284,7_285",
            "7_299:D:7_277,1_179,1_166,4_98,4_99,2_95,3_92,3_149,3_146,12_176,1_295,1_194,7_275",
            "7_300:D:2_148",
            "8_78:L:8_68,8_77",
            "8_167:D:8_157,8_160,8_166",
            "9_61:L:EVERYTHING",
            "9_151:D:1_168,9_109,2_84,6_121,9_127,9_134,9_147",
            "10_26:L:1_128,1_129,1_127,1_136",
            "10_29:D:7_277,10_45,7_275",
            "12_88:L:12_75,12_73",
            "12_89:L:12_87,11_42,12_42",
            "12_179:D:12_167,12_165",
            "12_180:D:12_178,11_93,11_65,1_194,1_168,1_324,1_196,1_304",
            "13_46:L:13_32,13_31,13_24",
            "13_73:D:13_77,13_76,13_65",
            "14_52:L:12_83,14_51,12_81",
            "14_113:D:12_169,14_114,12_171,14_96,4_122,7_292",
            "109_4:L:5_76,5_78,5_77",
            "109_12:D:6_141,7_240,5_165,5_115,223_9,5_164,223_8,1281_19,224_1,1108_26,1230_22,6_171,7_182,7_223,13_86,1100_16,LOCATIONS",
            "110_4:L:EVERYTHING",
            "110_6:D:6_162,6_170,6_164",
            "111_4:L:1_135,1_136",
            "111_6:D:2_143,1_281,1_285,1_297",
            "112_1:L:EVERYTHING",
            "112_15:D:112_20,6_162,2_89,6_150,6_171,6_169,7_182",
            "201_39:D:1_289,1_301,1_290",
            "203_19:L:EVERYTHING",
            "204_32:L:204_26,204_27,206_8,204_14",
            "208_25:L:217_34,208_14,8_73,9_34",
            "208_26:L:1_135,208_24,208_17,1_139,9_58",
            "208_57:D:204_53,221_23,208_40,6_147",
            "209_29:L:209_23,209_25,209_18,208_24,1_139,9_58",
            "210_25:L:12_42,12_87,11_42",
            "211_26:D:211_11,211_17,7_275,12_165,203_31,226_2,1273_13,2273_13,211_23,LOCATIONS",
            "211_36:L:210_1,204_27,211_48",
            "213_31:D:4_135,209_50,10_51,5_165,15_160,9_176,101_5,213_16,1106_46,1230_19,219_26,1110_12,1210_27,LOCATIONS",
            "213_32:D:1_317,12_109,213_23,9_147,213_10",
            "215_17:L:EVERYTHING",
            "216_11:D:216_7,216_13,216_15,216_18,2_143",
            "219_1:D:219_11,219_20,219_13,219_10",
            "219_48:L:219_38,219_41",
            "221_67:L:221_53,221_54,211_53,221_65",
            "222_14:D:3_148,217_12,222_9,209_42,13_82",
            "222_27:L:3_55,3_61,3_62",
            "222_30:D:13_82,1_230,1102_46,1210_50,3_143,7_237,11_77,1282_3,209_42,101_5,219_26,1110_12,1210_27,LOCATIONS",
            "225_32:D:225_15,211_19,225_17,225_34",
            "225_53:L:4_28,225_40,4_89,5_77,225_57,4_84,4_2,1_109,12_68,207_10,1105_25,1220_107,225_55,1105_14,1220_130,4_44,225_58,217_33,216_26,5_76,7_81,13_47,1100_7,101_2,1110_5,1210_104,LOCATIONS",
            "226_12:D:5_165,11_72,2_143,216_7,4_167,5_115,223_9,5_164,223_8,1281_19,7_223,8_157,9_124,201_29,601_78,1111_19,9_142,226_6,1112_33,1220_36,LOCATIONS",
            "226_28:L:226_21,226_22,226_23,226_14,226_18,226_26,226_24",
            "227_11:D:EVERYTHING",
            "301_2:L:5_30,5_77,5_76,219_47,1106_22,1220_135,LOCATIONS",
            "301_4:D:6_171,1_289,7_182,12_175,203_33,6_148,LOCATIONS",
            "601_29:D:EVERYTHING",
            "601_87:D:7_277,7_275,12_165,203_31,226_2,201_38,101_5,219_26,1110_12,1210_27,601_73,1117_11,601_95,LOCATIONS",
            "601_146:L:EVERYTHING",
            "702_210042:D:2_148,220_3,3_126,7_275,12_165,203_31,226_2,8_135,12_131,13_66,601_34,1100_12,LOCATIONS",
            "1104_11:L:7_64,111_3,7_69,3_55,1_109,12_68,200_43,601_237,1104_12,7_107,7_123,LOCATIONS",
            "1104_40:D:5_120,3_143,3_95,223_11,3_100,1104_34,3_158,222_3,1104_27,1220_83,200_108,1106_38,1220_38,11_77,1282_3,13_60,LOCATIONS",
            "1109_24:L:EVERYTHING",
            "1115_12:L:1_135,2_60,3_55,1115_22,1240_102,1115_33",
            "1115_50:D:1_289,1_301,1_295,1_293,6_171,7_182",
            "1116_11:L:12_73,1116_7,12_28,12_47,7_116,4_48",
            "1117_10:L:12_76",
            "1117_17:D:108_6,2_139,1_284,11_80,7_277,7_275,1_324,219_27,12_165,203_31,226_2,201_38,1117_18,101_5,219_26,1110_12,1210_27,601_73,1117_11,1117_14,1117_15,1240_64,LOCATIONS",
            "1210_68:D:1_289,1_301,1_295,1_293,6_171",
            "1220_72:D:3_143,1282_8,3_148,1220_38,1220_31,3_158,11_77,1282_3,104_7,3_149,1_168,3_87,3_157,3_144,1_301,1_308,5_120,1_267,12_157,3_95,223_11,222_3,1104_27,1220_83,200_108,1106_38,222_17,LOCATIONS",
            "1220_163:L:3_61,3_63,3_56,3_62,3_57,7_64,5_79,7_123,3_6,1_17,3_69,3_72,2_18,7_107,1_134,205_1,3_55,1261_112,111_3,7_69",
            "1240_107:L:EVERYTHING",
            "1250_78:L:12_73,1116_7,12_28,12_47,7_116,4_48",
            "1250_82:L:12_76",
            "1261_108:L:EVERYTHING",
            "1273_20:D:1273_17,601_150,1273_13",
            "1273_42:L:EVERYTHING",
            "1273_43:L:EVERYTHING",
            "1281_24:D:EVERYTHING",
            "1281_44:L:EVERYTHING",
            "1291_29:D:1291_19,1291_11",
            "1291_69:L:1291_57,1291_50",
            "2220_72:D:3_143,1282_8,1220_38,1220_31,3_158,11_77,104_7,3_157,7_222,5_120,1_267,12_157,3_95,223_11,222_3,1104_27,1220_83,200_108,1106_38,222_17,LOCATIONS",
            "2220_163:L:3_61,3_63,3_56,3_62,3_57,3_6,3_69,7_107,3_55,1261_112,111_3,7_69",
            "2220_1072:D:3_143,1282_8,1220_38,1220_31,3_158,11_77,1282_3,104_7,3_157,5_120,1_267,12_157,3_95,223_11,222_3,1104_27,1220_83,200_108,1106_38,222_17,LOCATIONS",
            "2240_58:D:108_6,2_139,1_284,11_80,7_277,7_275,1_324,219_27,12_165,203_31,226_2,201_38,1117_18,101_5,219_26,1110_12,1210_27,601_73,1117_11,1117_14,1117_15,1240_64,LOCATIONS",
            "2240_1058:D:EVERYTHING",
            "2250_82:L:12_76",
            "2273_20:D:1273_17,601_150,1273_13",
            "2281_24:D:EVERYTHING",
            "2281_44:L:EVERYTHING",
            "2282_10:D:EVERYTHING",
            "2291_69:L:EVERYTHING",
            "2291_1069:L:EVERYTHING",
            "2291_2069:L:EVERYTHING"
    };

    // For Objectives whose text does not name every card they need: the locations of the side
    private static final String DARK_LOCATIONS = "1_281,1_282,1_283,1_284,1_285,1_286,1_287,1_288,1_289,1_290,1_291,1_292,1_293,1_294,1_295,1_296,1_297,1_298,2_143,2_144,2_146,2_147,2_148,2_150,3_143,3_144,3_145,3_146,"
            + "3_147,3_148,3_149,3_150,3_151,4_154,4_155,4_156,4_157,4_158,4_159,4_160,4_161,4_162,4_163,4_164,5_164,5_165,5_166,5_167,5_168,5_169,5_170,5_171,5_172,5_173,5_174,6_162,"
            + "6_163,6_164,6_165,6_166,6_168,6_169,6_170,6_171,7_269,7_270,7_271,7_272,7_273,7_274,7_275,7_276,7_277,7_278,7_279,7_280,7_281,7_282,7_283,7_284,7_285,7_286,7_287,7_288,"
            + "7_289,7_290,7_291,7_292,7_293,7_294,7_295,8_156,8_157,8_158,8_159,8_160,8_161,8_162,8_163,8_164,8_165,8_166,9_142,9_143,9_144,9_145,9_146,9_147,9_148,9_149,9_150,11_92,"
            + "11_93,11_94,12_164,12_167,12_168,12_169,12_170,12_171,12_172,12_173,12_174,12_176,12_177,12_178,13_57,13_76,13_77,14_111,14_112,101_4,102_7,104_4,106_12,106_18,112_12,"
            + "112_20,200_126,201_38,203_31,203_32,203_32,203_33,203_34,203_34,204_51,204_51,204_52,204_52,204_53,204_53,208_48,208_49,208_50,208_50,208_51,208_51,208_52,208_52,208_53,"
            + "208_53,208_54,208_54,208_55,208_55,208_56,209_49,209_49,209_50,209_50,209_51,209_51,210_39,210_39,211_17,211_17,211_18,211_18,211_19,211_19,211_20,211_20,211_21,211_21,"
            + "211_22,211_22,211_27,211_27,213_23,213_23,213_24,213_25,213_25,213_26,213_26,213_27,213_27,213_28,213_28,213_29,213_29,213_30,214_4,214_4,214_6,214_6,216_4,216_4,216_7,"
            + "216_9,216_9,216_10,216_13,216_13,216_14,216_14,216_15,216_15,216_16,216_16,216_17,216_17,217_9,217_12,217_15,217_15,218_10,218_10,218_12,219_10,219_10,219_11,219_11,"
            + "219_12,219_12,219_13,219_13,219_14,219_14,220_3,221_11,221_23,221_23,221_33,221_34,221_35,221_35,221_36,221_37,222_9,222_9,223_8,224_5,225_15,225_15,225_16,225_16,225_17,"
            + "225_17,225_28,225_28,225_29,225_29,225_30,226_1,227_3,227_3,227_9,227_9,227_10,227_10,227_13,227_13,227_15,227_15,227_16,227_16,601_14,601_14,601_15,601_15,601_16,601_16,"
            + "601_150,601_202,601_270,601_270,601_271,601_271,1113_15,1113_15,1113_17,1113_17,1113_18,1113_18,1113_19,1113_19,1113_20,1113_20,1113_21,1113_21,1113_24,1113_24,1115_65,"
            + "1116_41,1116_41,1116_53,1116_54,1116_54,1210_73,1230_50,1240_49,1240_50,1240_51,1240_52,1240_53,1240_54,1240_55,1240_56,1240_56,1261_52,1261_53,1261_53,1261_55,1262_13,"
            + "1263_16,1263_16,1271_22,1271_23,1272_11,1272_11,1272_12,1272_12,1273_17,1273_17,1273_18,1273_18,1281_19,1281_21,1281_21,1281_22,1281_22,1282_8,1283_12,1283_13,1283_13,"
            + "1283_14,1291_15,1291_16,1291_16,1291_17,1291_18,1291_18,1291_19,1291_19,1291_21,1291_21,1291_22,1291_22,1291_23,1291_23,1291_24,1291_24,1291_25,1291_25,1292_4,2271_22,"
            + "2273_17,2283_12";
    private static final String LIGHT_LOCATIONS = "1_121,1_122,1_123,1_124,1_125,1_126,1_127,1_128,1_129,1_130,1_131,1_132,1_133,1_134,1_135,1_136,1_137,1_138,1_139,2_60,2_61,2_62,2_64,2_65,2_67,2_68,3_55,3_56,3_57,3_58,"
            + "3_59,3_60,3_61,3_62,3_63,3_64,4_80,4_81,4_82,4_83,4_84,4_85,4_86,4_87,4_88,4_89,4_90,5_76,5_77,5_78,5_79,5_80,5_81,5_82,5_83,5_84,5_85,6_81,6_82,6_83,6_84,6_85,6_86,6_87,"
            + "7_110,7_111,7_112,7_113,7_114,7_115,7_116,7_117,7_118,7_119,7_120,7_121,7_122,7_123,7_124,7_125,7_126,7_127,7_128,7_129,7_130,7_131,7_132,7_133,7_134,8_67,8_68,8_69,8_70,"
            + "8_71,8_72,8_73,8_74,8_75,8_76,8_77,9_56,9_57,9_58,9_59,9_60,11_42,11_43,11_44,11_45,11_46,12_74,12_75,12_76,12_77,12_78,12_79,12_80,12_81,12_82,12_83,12_85,12_86,12_87,"
            + "13_31,13_32,14_48,14_49,14_50,14_51,15_156,101_1,106_2,106_8,112_2,112_9,200_57,200_57,200_58,200_58,201_16,201_17,204_24,204_25,204_26,204_26,204_27,204_27,204_28,204_28,"
            + "204_29,204_29,204_30,204_30,204_31,204_31,205_6,207_16,207_16,208_23,208_24,209_23,209_23,209_24,209_24,209_25,209_25,209_26,209_26,209_27,209_27,209_28,210_1,210_1,"
            + "210_15,211_32,211_37,211_37,211_38,211_38,211_39,211_39,211_40,211_40,211_41,211_41,211_42,211_42,211_43,211_43,211_44,211_44,211_45,211_45,211_46,211_46,211_47,211_47,"
            + "211_48,211_48,213_55,213_56,213_56,213_57,214_19,215_6,215_6,215_7,215_8,215_8,215_9,215_13,215_13,215_14,215_14,216_25,216_25,216_26,216_32,216_32,216_33,216_33,216_43,"
            + "217_27,217_27,217_33,217_34,217_34,217_39,217_39,217_44,217_44,217_47,217_47,217_48,218_17,218_18,218_18,218_22,218_22,218_28,218_28,218_30,219_31,219_31,219_36,219_36,"
            + "219_37,219_37,219_38,219_38,219_39,219_39,219_40,219_40,219_41,219_41,219_42,219_42,220_8,221_48,221_48,221_52,221_52,221_53,221_53,221_54,221_54,221_62,221_62,221_63,"
            + "221_63,221_74,221_74,221_75,222_22,223_36,223_36,223_38,223_48,224_13,224_22,225_40,225_40,225_41,225_44,226_15,226_15,226_16,226_16,226_17,226_17,226_21,226_21,226_22,"
            + "226_22,226_23,226_23,601_60,601_136,601_245,601_246,601_256,601_256,601_257,601_257,1104_10,1112_9,1113_3,1113_3,1113_4,1113_9,1113_9,1115_9,1115_22,1115_22,1115_23,"
            + "1115_23,1115_24,1115_24,1115_25,1115_25,1115_30,1116_7,1116_7,1116_15,1116_16,1116_16,1116_17,1116_17,1116_27,1116_30,1116_39,1116_39,1117_4,1117_4,1210_173,1210_173,"
            + "1210_174,1220_161,1230_111,1240_101,1240_102,1240_103,1240_104,1240_105,1240_106,1250_70,1250_71,1250_72,1250_74,1250_75,1250_76,1250_77,1261_111,1261_112,1261_113,"
            + "1261_114,1261_114,1263_30,1263_30,1263_32,1263_32,1272_28,1273_39,1273_39,1273_40,1274_22,1281_39,1281_39,1281_40,1281_40,1281_41,1281_41,1281_42,1281_43,1282_28,1283_24,"
            + "1283_24,1283_25,1291_56,1291_56,1291_57,1291_58,1291_58,1291_59,1291_59,1291_61,1291_61,1291_62,1291_62,1291_63,1291_63,1291_64,1291_64,2272_28,2273_41";

    @Test
    public void ObjectivesStartInEverySeat() {
        //test1: each Objective in a game for two, then in each seat of a free-for-all for three and as the partner in 2 against 2
        List<String> wrong = new ArrayList<>(), notStarted = new ArrayList<>();
        for (String row : OBJECTIVES) {
            String[] parts = row.split(":", -1);
            parts[2] = parts[2].replace("LOCATIONS", parts[1].equals("D") ? DARK_LOCATIONS : LIGHT_LOCATIONS).replaceAll("^,", "");
            if (parts[2].equals("EVERYTHING"))
                parts[2] = everything(parts[0], parts[1].equals("D") ? D : L);
            Side side = parts[1].equals("D") ? D : L, other = side == D ? L : D;
            String forTwo = start(SeatPlan.Mode.ONE_ON_ONE, 1, parts[0], parts[2], new Side[]{D, L});
            if (!forTwo.contains(parts[0] + " "))
                notStarted.add(parts[0] + " " + forTwo);
            for (int seat = 1; seat <= 3; seat++) {
                Side[] sides = {other, other, other};
                sides[seat - 1] = side;
                String now = start(SeatPlan.Mode.FREE_FOR_ALL_3, seat, parts[0], parts[2], sides);
                if (!sameCards(now, forTwo))
                    wrong.add(parts[0] + " seat " + seat + ": " + now + " instead of " + forTwo);
            }
            String partner = start(SeatPlan.Mode.TWO_ON_TWO, 3, parts[0], parts[2], new Side[]{side, other, side, other});
            if (!sameCards(partner, forTwo))
                wrong.add(parts[0] + " as a partner: " + partner + " instead of " + forTwo);
        }
        assertTrue("Not started with two: " + notStarted, notStarted.size() <= 5);
        assertEquals(Collections.emptyList(), wrong);
    }

    /** One of each card of this side: for Objectives that need special cards by icon or by kind. */
    private static String everything(String objective, Side side) {
        int ownSet = Integer.parseInt(objective.substring(0, objective.indexOf('_')));
        List<String> ids = new ArrayList<>();
        for (int set = 1; set <= 2300; set++) {
            if (set > 14 && set < 101 || set > 112 && set < 200 || set > 230 && set != ownSet && set != ownSet % 1000 + 1000)
                continue;
            for (int card = 1; card <= 200; card++) {
                String id = set + "_" + card;
                try {
                    SwccgCardBlueprint blueprint = SeatsTable.LIBRARY.getSwccgoCardBlueprint(id);
                    if (blueprint != null && blueprint.getSide() == side && blueprint.getCardCategory() != CardCategory.OBJECTIVE)
                        ids.add(id);
                } catch (RuntimeException e) {
                    // There is no such card
                }
            }
        }
        return String.join(",", ids);
    }

    /** Where the Objective lets the player choose, the simplest answer can be another card: then their number counts. */
    private static boolean sameCards(String now, String forTwo) {
        return now.split(",").length == forTwo.split(",").length && now.contains("flipped") == forTwo.contains("flipped") && !now.startsWith("failed");
    }

    /** The cards of the player with the Objective that are on table when the first turn starts, by blueprint id. */
    private static String start(SeatPlan.Mode mode, int seat, String objective, String cards, Side[] sides) {
        String player = "p" + seat;
        if (mode == SeatPlan.Mode.ONE_ON_ONE)
            player = objectiveSide(objective) == D ? "p1" : "p2";
        List<String> decks = new ArrayList<>();
        for (int i = 1; i <= sides.length; i++) {
            boolean dark = sides[i - 1] == D;
            List<String> deck = new ArrayList<>();
            if (("p" + i).equals(player)) {
                deck.add(objective);
                if (!cards.isEmpty())
                    deck.addAll(Arrays.asList(cards.split(",")));
            }
            // A site to start with, characters, and the same for everybody
            else
                deck.add(dark ? "1_295" : "1_133");
            for (int j = 0; j < 30; j++)
                deck.add(dark ? "1_194" : "1_28");
            decks.add(String.join(",", deck));
        }
        try {
            SeatsTable table = new SeatsTable(mode, decks, "open", sides);
            table.game.startGame();
            for (int i = 0; i < 600 && table.state().getCurrentPhase() == Phase.PLAY_STARTING_CARDS; i++) {
                for (String each : new ArrayList<>(table.feedback.getUsersPendingDecision())) {
                    AwaitingDecision decision = table.feedback.getAwaitingDecision(each);
                    String[] blueprints = decision == null ? null : decision.getDecisionParameters().get("blueprintId");
                    int index = blueprints == null ? -1 : Arrays.asList(blueprints).indexOf(objective);
                    if (index >= 0 && each.equals(player) && decision.getText().toLowerCase().contains("objective"))
                        table.answers(each, decision.getDecisionParameters().get("cardId")[index]);
                    else
                        table.playUntil(() -> false, 1);
                    break;
                }
            }
            TreeSet<String> onTable = new TreeSet<>();
            for (PhysicalCard card : Filters.filterAllOnTable(table.game, Filters.owner(player)))
                onTable.add(card.getBlueprintId(true) + (card.isFlipped() ? " flipped" : " "));
            return onTable.toString();
        } catch (Exception | AssertionError e) {
            return "failed: " + e;
        }
    }

    @Test
    public void OneOpponentPutsACardOnTableAtTheStart() throws Exception {
        //test2: "a Rebel from opponent's Reserve Deck" and "opponent may deploy up to two aliens": the owner chooses which opponent, and that opponent chooses the card
        for (String[] each : new String[][]{{"7_296", "1_28"}, {"110_4", "1_172"}, {"208_57", "1_17"}}) {
            Side side = objectiveSide(each[0]), other = side == D ? L : D;
            String cards = "";
            for (String row : OBJECTIVES)
                if (row.startsWith(each[0] + ":"))
                    cards = row.split(":")[2];
            if (cards.equals("EVERYTHING"))
                cards = everything(each[0], side);
            String others = String.join(",", Collections.nCopies(20, each[1]));
            SeatsTable table = new SeatsTable(SeatPlan.Mode.FREE_FOR_ALL_3, Arrays.asList(each[0] + "," + cards, others, others), "open", side, other, other);
            table.game.startGame();
            boolean askedWhom = false, askedP2 = false;
            for (int i = 0; i < 600 && table.state().getCurrentPhase() == Phase.PLAY_STARTING_CARDS; i++) {
                for (String player : new ArrayList<>(table.feedback.getUsersPendingDecision())) {
                    AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
                    askedWhom |= player.equals("p1") && decision.getText().endsWith("whom?");
                    if (player.equals("p2") && decision.getText().contains("Choose "))
                        askedP2 = true;
                    assertFalse(decision.getText(), player.equals("p3") && decision.getText().contains("Choose "));
                    String[] blueprints = decision.getDecisionParameters().get("blueprintId");
                    int index = blueprints == null ? -1 : Arrays.asList(blueprints).indexOf(player.equals("p1") ? each[0] : each[1]);
                    if (index >= 0 && (!player.equals("p1") || decision.getText().toLowerCase().contains("objective")))
                        table.answers(player, decision.getDecisionParameters().get("cardId")[index]);
                    else
                        table.playUntil(() -> false, 1);
                    break;
                }
            }
            assertTrue(each[0], askedWhom && askedP2);
            // The Resistance Agent is only shown; the Rebel and the alien come on table
            assertEquals(each[0], each[0].equals("208_57") ? 0 : 1, Filters.filterAllOnTable(table.game, Filters.owner("p2")).size());
            assertEquals(each[0], 0, Filters.filterAllOnTable(table.game, Filters.owner("p3")).size());
        }
    }

    private static Side objectiveSide(String objective) {
        for (String row : OBJECTIVES) {
            if (row.startsWith(objective + ":"))
                return row.split(":", -1)[1].equals("D") ? D : L;
        }
        throw new IllegalArgumentException(objective);
    }
}
