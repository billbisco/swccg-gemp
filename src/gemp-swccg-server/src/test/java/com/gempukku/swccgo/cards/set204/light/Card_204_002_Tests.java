package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_204_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bail", "204_2");
                    put("scout", "3_16");
                    put("r2", "2_14");
                    put("tapes", "203_14");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("battery", "1_323");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BailOrganaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bail").getBlueprint();

        assertEquals("Bail Organa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getPolitics(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.REBEL);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void BailOrganaAddsOneToForceDrainsWithYourLowAbilityAlderaanianWhileStolenDataTapesOnTable() {
        var scn = GetScenario();
        var bail = scn.GetLSCard("bail");
        var scout = scn.GetLSCard("scout");
        var r2 = scn.GetLSCard("r2");
        var tapes = scn.GetLSCard("tapes");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, bail, r2);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS), scn.epsilon);
        scn.AttachCardsTo(r2, tapes);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(dsSite, scout);
        scn.MoveCardsToLocation(lsSite, bail);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS), scn.epsilon);
    }

    @Test
    public void BailOrganaAddsOneBattleDestinyAndProtectsACorvetteFromWeaponsWhileAboard() {
        var scn = GetScenario();
        var bail = scn.GetLSCard("bail");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var destroyer = scn.GetDSCard("destroyer");
        var battery = scn.GetDSCard("battery");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, corvette, xwing, destroyer);
        scn.BoardAsPassenger(corvette, bail);
        scn.AttachCardsTo(destroyer, battery);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.DSUseCardAction(battery, "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(xwing));
        assertTrue(scn.DSHasCardChoiceNotAvailable(corvette));
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
}
