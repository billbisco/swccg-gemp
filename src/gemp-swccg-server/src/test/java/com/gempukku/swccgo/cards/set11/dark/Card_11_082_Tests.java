package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_082_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("join", "11_82");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("bib", "6_98");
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
    public void JoinMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("join").getBlueprint();

        assertEquals("Join Me!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader hits the given character with his lightsaber; Light Side passes. */
    private void HitWithLightsaber(VirtualTableScenario scn, PhysicalCardImpl target, int force) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("vader"), scn.GetDSCard("bib"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("join"));
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DrainDSForcePileTo(force);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(target);

        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();

        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
        scn.LSPass();
    }

    @Test
    public void JoinMePlacesLukeInUsedPileWhenOpponentChoosesThat() {
        var scn = GetScenario();
        //test1: Light Side chooses
        //test2: 3 Force used, Luke in his owner's Used Pile
        var luke = scn.GetLSCard("luke");
        var join = scn.GetDSCard("join");

        HitWithLightsaber(scn, luke, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(join);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose effect"); //test1
        scn.LSChooseOption("Place Luke in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, luke); //test2
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, join);
    }

    @Test
    public void JoinMeCrossesLukeOverAtEndOfTurnWhenOpponentChoosesThat() {
        var scn = GetScenario();
        //test1: Luke is no longer hit
        //test2: he may not be forfeited this battle, Leia may
        //test3: he crosses at the end of the turn, not before
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var join = scn.GetDSCard("join");

        HitWithLightsaber(scn, luke, 3);
        assertTrue(luke.isHit());
        scn.DSPlayCard(join);
        scn.PassAllResponses();
        scn.LSChooseOption("Luke crosses to the Dark Side at end of turn");
        scn.PassAllResponses();
        assertFalse(luke.isHit()); //test1
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertTrue(scn.LSHasCardChoiceAvailable(leia)); //test2
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(scn.LS, luke.getOwner()); //test3
        assertAtLocation(scn.GetDSStartingLocation(), luke);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.DS, luke.getOwner());
        assertAtLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void JoinMeCannotBePlayedWhenAnotherCharacterIsHit() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var join = scn.GetDSCard("join");

        HitWithLightsaber(scn, leia, 3);
        assertTrue(leia.isHit());
        scn.DSExpectDecision("Optional responses");
        assertFalse(scn.DSCardPlayAvailable(join));
    }

    @Test
    public void JoinMeCannotBePlayedWithTwoForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var join = scn.GetDSCard("join");

        HitWithLightsaber(scn, luke, 2);
        assertTrue(luke.isHit());
        scn.DSExpectDecision("Optional responses");
        assertFalse(scn.DSCardPlayAvailable(join));
    }
}
