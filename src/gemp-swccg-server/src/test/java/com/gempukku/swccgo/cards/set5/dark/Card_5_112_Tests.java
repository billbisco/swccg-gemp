package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("r2", "2_14");
                    put("welder", "6_49");
                }},
                new HashMap<>() {{
                    put("easy", "5_112");
                    put("chamber", "5_166");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void AllTooEasyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("easy").getBlueprint();

        assertEquals("All Too Easy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Control));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario VaderSwingsAtLuke(boolean atChamber, int destiny) {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        var site = atChamber ? chamber : scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(scn.GetDSCard("easy"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), luke);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(luke);
        return scn;
    }

    /** Passes responses until All Too Easy is offered; says whether it was. */
    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("easy"));
            if (offeredNow)
            return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void AllTooEasyCapturesAndFreezesCharacterAboutToBeHitByLightsaberInsteadOfHit() {
        var scn = VaderSwingsAtLuke(true, 5);
        var luke = scn.GetLSCard("luke");
        var easy = scn.GetDSCard("easy");
        assertTrue(Offered(scn));
        scn.DSPlayCard(easy);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertFalse(luke.isHit());
        assertTrue(luke.isCaptive());
        assertTrue(luke.isFrozen());
        assertTrue(scn.IsAttachedTo(luke, easy));
    }

    @Test
    public void AllTooEasyMayBeDeclinedAndCharacterIsHit() {
        var scn = VaderSwingsAtLuke(true, 5);
        assertTrue(Offered(scn));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertInHand(scn.GetDSCard("easy"));
    }

    @Test
    public void AllTooEasyIsNotOfferedAtAnotherSiteOrOnMiss() {
        //test1: Luke is hit at another site; test2: 0 + 0 misses him
        var scn = VaderSwingsAtLuke(false, 5);
        assertFalse(Offered(scn)); //test1
        assertTrue(scn.GetLSCard("luke").isHit());
        scn = VaderSwingsAtLuke(true, 0);
        assertFalse(Offered(scn)); //test2
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void AllTooEasyIsLostIfCaptiveIsReleased() {
        var scn = VaderSwingsAtLuke(true, 5);
        var luke = scn.GetLSCard("luke");
        var easy = scn.GetDSCard("easy");
        assertTrue(Offered(scn));
        scn.DSPlayCard(easy);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        scn.SkipToDamageSegment();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("welder"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(luke, easy));
        scn.LSUseCardAction(scn.GetLSCard("welder"));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertTrue(scn.GetDSLostPile().contains(easy));
    }
}
