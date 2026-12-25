package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Artoo */
public class Card_6_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_3");
                    put("hero", "5_25");
                    put("gift", "6_52");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("djas", "1_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ArtooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Artoo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(6, card.getAlternateDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.R2D2);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
    }

    @Test
    public void ArtooTakesHeroOfAThousandDevicesOrAGiftIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("hero"), scn.GetLSCard("gift"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("hero"), scn.GetLSCard("gift"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("gift"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("gift"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** Dark Side draws battle destiny 5 against Luke, Artoo and perhaps Threepio; says whether Artoo's action is offered then. */
    private boolean IsSubtractOffered(VirtualTableScenario scn, boolean withThreepio) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("card"), scn.GetDSCard("djas"));
        scn.MoveCardsToLocation(withThreepio ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ArtooMaySubtractOneFromOpponentsBattleDestinyOnlyWithThreepio() {
        var scn = GetScenario();
        assertTrue(IsSubtractOffered(scn, true));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(5 - 1, scn.GetDSTotalDestiny());
        assertFalse(IsSubtractOffered(GetScenario(), false));
    }

    @Test
    public void ArtooSubtractingFromBattleDestinyMayBeDeclined() {
        var scn = GetScenario();
        assertTrue(IsSubtractOffered(scn, true));
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(5, scn.GetDSTotalDestiny());
    }
}
