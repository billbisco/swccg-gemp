package com.gempukku.swccgo.cards.set1271.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public final class LegacyVaderScenario {
    private LegacyVaderScenario() {}

    public static VirtualTableScenario scenario() {
        return scenario("1271_2");
    }

    /** The fixture with another version of Darth Vader, More Machine Than Man. */
    public static VirtualTableScenario scenario(String vaderId) {
        var light = new HashMap<String, String>();
        light.put("luke", "1_19");
        light.put("obi", "1_21");
        light.put("speeder", "3_69");
        light.put("fambaa", "14_59");
        light.put("booma", "14_63");
        light.put("clash", "5_38");
        light.put("farm", "1_132");
        light.put("journal", "10_15");
        light.put("fury", "5_29");
        var dark = new HashMap<String, String>();
        dark.put("vader", vaderId);
        dark.put("rise", "1271_19");
        dark.put("limbs", "1271_13");
        dark.put("cape", "1271_14");
        dark.put("cybernetic", "1271_15");
        dark.put("helmet", "1271_16");
        dark.put("mask", "1271_17");
        dark.put("premiereVader", "1_168");
        dark.put("lightsaber", "1_314");
        dark.put("trooper", "1_194");
        dark.put("darkJediPresence", "1_240");
        dark.put("devastator", "1_301");
        dark.put("customTie", "1_306");
        dark.put("system", "1_282");
        dark.put("empiresBack", "1210_67");
        dark.put("tarkin", "1_179");
        return new VirtualTableScenario(light, dark, 40, 40,
            StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
            StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
            StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    public static VirtualTableScenario board(String equipment) {
        return board("1271_2", equipment);
    }

    public static VirtualTableScenario board(String vaderId, String equipment) {
        var s = scenario(vaderId);
        s.StartGame();
        s.MoveCardsToDSSideOfTable(s.GetDSCard("rise"));
        s.MoveCardsToLocation(s.GetDSStartingLocation(), s.GetDSCard("vader"));
        s.MoveLocationToTable(s.GetLSCard("farm"));
        if (equipment != null) s.AttachCardsTo(s.GetDSCard("vader"), s.GetDSCard(equipment));
        return s;
    }

    public static void equipmentStats(String key, String title, int destiny, boolean virtual, Icon... additionalIcons) {
        var s = scenario();
        var b = s.GetDSCard(key).getBlueprint();
        assertEquals(title, b.getTitle());
        assertEquals(destiny, b.getDestiny(), s.epsilon);
        assertEquals(Side.DARK, b.getSide());
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertEquals(CardCategory.EFFECT, b.getCardCategory());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_7_1, b.getExpansionSet());
        assertEquals(Rarity.V, b.getRarity());
        assertEquals(virtual, b.hasVirtualSuffix());
        s.BlueprintCardTypeCheck(b, List.of(CardType.EFFECT));
        var icons = new ArrayList<>(List.of(Icon.EFFECT, Icon.VADER, Icon.LEGACY_BLOCK_7));
        icons.addAll(List.of(additionalIcons));
        s.BlueprintIconCheck(b, icons);
        s.BlueprintKeywordCheck(b, List.of());
    }

    public static VirtualTableScenario prepareBoomaBattle(String equipment) {
        var s = board(equipment);
        var fambaa = s.GetLSCard("fambaa");
        s.MoveCardsToLocation(s.GetDSStartingLocation(), fambaa, s.GetLSCard("luke"));
        s.AttachCardsTo(fambaa, s.GetLSCard("booma"));
        s.SkipToLSTurn(Phase.CONTROL);
        s.EnsureLSForcePile(10);
        s.SkipToPhase(Phase.BATTLE);
        s.StartBattleAndSkipToWeaponsSegment(s.LS, s.GetDSStartingLocation());
        s.PrepareLSDestiny(0);
        return s;
    }

    public static void fireBooma(VirtualTableScenario s) {
        var weapon = s.GetLSCard("booma");
        s.LSUseCardAction(weapon, "Fire");
        for (int i = 0; i < 20; i++) {
            if (s.DSAnyActionsAvailable() && s.DSActionAvailable("Lose 4 Force to take Vader")) break;
            if (!s.GetCurrentDecision().getText().toLowerCase(java.util.Locale.ROOT).contains("optional response")) break;
            s.PlayerPass(s.GetDecidingPlayer());
        }
        assertNotEquals("Booma must draw the prepared card", s.GetLSDestiny(0), s.gameState().getTopOfReserveDeck(s.LS));
        if (s.DSHasCardChoiceAvailable(s.GetDSCard("vader"))) s.DSChooseCard(s.GetDSCard("vader"));
    }
}
