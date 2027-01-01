package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_11_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("odds", "11_31");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("palpatine", "9_109");
                    put("curse", "2_88");
                    put("black3", "1_300");
                    put("interrupt", "1_249");
                    put("watto", "11_65");
                    put("cube", "11_90");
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
    public void ChangingTheOddsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("odds").getBlueprint();

        assertEquals("Changing The Odds", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ChangingTheOddsSubtractsOneFromOpponentsBattleDestiny() {
        var scn = GetScenario();
        var odds = scn.GetLSCard("odds");
        var luke = scn.GetLSCard("luke");
        var palpatine = scn.GetDSCard("palpatine");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, palpatine);
        scn.MoveCardsToLSHand(odds);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(odds)); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(odds);
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void ChangingTheOddsPlacesInterruptFromVerifiedReserveDeckOutOfPlay() {
        var scn = GetScenario();
        var odds = scn.GetLSCard("odds");
        var curse = scn.GetDSCard("curse");
        var interrupt = scn.GetDSCard("interrupt");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, curse);
        scn.MoveCardsToLSHand(odds);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(interrupt);
        scn.DSUseCardAction(curse, "Take card into hand");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSExpectDecision("Verify Reserve Deck");
        scn.LSDismissRevealedCards();
        scn.DSPass();
        scn.LSPlayCard(odds);
        scn.PassAllResponses();
        scn.LSChooseCard(interrupt);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, interrupt);
    }
}
