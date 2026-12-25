package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_223_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "223_44");
                    put("cannon", "3_72");
                }},
                new HashMap<>() {{
                    put("atatcannon", "3_158");
                    put("walker", "3_157");
                    put("hoth", "3_143");
                    put("plains", "3_148");
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QuantumStormStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Quantum Storm", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario Table(boolean quantumAtHoth) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        if (quantumAtHoth) scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetLSCard("card"));
        return scn;
    }

    private VirtualTableScenario BattleAtHoth(boolean yourCannon, boolean opponentsCannon) {
        var scn = Table(true);
        var plains = scn.GetDSCard("plains");
        if (yourCannon) scn.AttachCardsTo(plains, scn.GetLSCard("cannon"));
        if (opponentsCannon) {
            scn.MoveCardsToLocation(plains, scn.GetDSCard("walker"));
            scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("atatcannon"));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("hoth"));
        return scn;
    }

    @Test
    public void QuantumStormCancelsNoGameTextWithoutACannonAtARelatedSite() {
        var scn = BattleAtHoth(false, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel game text"));
    }

    @Test
    public void QuantumStormCancelsNoGameTextWithOnlyOpponentsHothCannonAtARelatedSite() {
        var scn = BattleAtHoth(false, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel game text"));
    }

    @Test
    public void QuantumStormCancelsACharactersGameTextOnceWithYourHothCannonAtARelatedSite() {
        var scn = BattleAtHoth(true, false);
        var vader = scn.GetDSCard("vader");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel game text");
        if (scn.LSHasCardChoiceAvailable(vader)) scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), vader));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel game text"));
    }

    @Test
    public void QuantumStormLetsYourWeaponsOnHothFireForFree() {
        for (boolean quantumAtHoth : new boolean[]{false, true}) {
            var scn = Table(quantumAtHoth);
            var plains = scn.GetDSCard("plains");
            scn.MoveCardsToLocation(plains, scn.GetDSCard("walker"));
            scn.AttachCardsTo(plains, scn.GetLSCard("cannon"));
            scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("atatcannon"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(quantumAtHoth ? 0 : 2, query.getFireWeaponCost(scn.gameState(), scn.GetLSCard("cannon"), null, null, 2), scn.epsilon);
            assertEquals(2, query.getFireWeaponCost(scn.gameState(), scn.GetDSCard("atatcannon"), null, null, 2), scn.epsilon);
        }
    }
}
