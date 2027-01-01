package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tread", "7_88");
                    put("ultimatum", "6_58");
                    put("scrambled", "7_74");
                    put("donot", "4_21");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("motti", "1_164");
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
    public void DontTreadOnMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tread").getBlueprint();

        assertEquals("Don't Tread On Me", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void DontTreadOnMeUsedAddsOneToYourJustDrawnWeaponDestiny() {
        var scn = GetScenario();
        //test1: a destiny equal to the defense value would miss
        //test2: + 1 hits
        var tread = scn.GetLSCard("tread");
        var rifle = scn.GetLSCard("rifle");
        var motti = scn.GetDSCard("motti");

        var dsLocation = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.LSPass(); // not played as a Starting Interrupt
        scn.MoveCardsToLSHand(tread);
        scn.MoveCardsToLocation(dsLocation, scn.GetLSFiller(1), motti);
        scn.AttachCardsTo(scn.GetLSFiller(1), rifle);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsLocation);
        scn.PrepareLSDestiny(scn.GetDefense(motti));
        scn.LSUseCardAction(rifle);
        scn.LSChooseCard(motti);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.GetLSAvailableActions().stream().anyMatch(x -> x.contains("Add 1 to weapon destiny")));
        assertFalse(motti.isHit()); //test1
        scn.LSPlayCard(tread, "Add 1 to weapon destiny");
        scn.PassAllResponses();
        assertTrue(motti.isHit()); //test2
        assertInZone(Zone.USED_PILE, tread);
    }

    @Test
    public void DontTreadOnMeStartingDeploysAnyOfThreeEffectsFromReserveDeckAndReturnsToReserveDeck() {
        var scn = GetScenario();
        //test1: exactly the three may be chosen
        //test2: chosen ones are deployed, the Interrupt is back in the Reserve Deck
        var tread = scn.GetLSCard("tread");
        var ultimatum = scn.GetLSCard("ultimatum");
        var scrambled = scn.GetLSCard("scrambled");
        var donot = scn.GetLSCard("donot");

        scn.StartGame();
        scn.LSChooseCard(tread);
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(ultimatum);
        scn.LSChooseCard(donot);
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsCardActive(ultimatum)); //test2
        assertTrue(scn.IsCardActive(donot));
        assertFalse(scn.IsCardActive(scrambled));
        assertInZone(Zone.RESERVE_DECK, tread);
    }
}
