package com.gempukku.swccgo.cards.set7.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_224_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sanctuary", "4_17");
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("bunker", "8_70");
                    put("edge", "1_101");
                }},
                new HashMap<>() {{
                    put("coward", "7_224");
                    put("vader", "1_168");
                    put("system", "1_288");
                    put("field", "4_155");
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
    public void ComeHereYouBigCowardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("coward").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Puts the Effect on table; Light Side occupies one battleground, or both. */
    private void Setup(VirtualTableScenario scn, boolean twoBattlegrounds) {
        var coward = scn.GetDSCard("coward");
        var luke = scn.GetLSCard("luke");
        var rebel2 = scn.GetLSCard("rebel2");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(coward);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        if (twoBattlegrounds)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rebel2);
    }

    @Test
    public void ComeHereYouBigCowardCancelsAsteroidSanctuaryUnlessOpponentOccupiesTwoBattlegrounds() {
        var scn = GetScenario();
        for (var two : new boolean[] {false, true}) {
            scn = GetScenario();
            var field = scn.GetDSCard("field");
            var sanctuary = scn.GetLSCard("sanctuary");
            Setup(scn, two);
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            scn.MoveLocationToTable(field);
            scn.AttachCardsTo(field, sanctuary);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(two, scn.IsAttachedTo(field, sanctuary));
        }
    }

    /** Light Side drains at the site; how much Force does Dark Side lose? */
    private int ForceDrained(VirtualTableScenario scn, PhysicalCardImpl site, boolean twoBattlegrounds) {
        var rebel = scn.GetLSCard("rebel");
        Setup(scn, twoBattlegrounds);
        if (site == scn.GetLSCard("bunker"))
            scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, rebel);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        if (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsForceDrainsAtNonBattlegroundLocationsOnly() {
        var scn = GetScenario();
        //test1: at the Bunker (no Light Side icon)
        //test2: not if opponent occupies two battlegrounds
        //test3: not at a battleground
        assertEquals(0, ForceDrained(scn, scn.GetLSCard("bunker"), false)); //test1
        scn = GetScenario();
        assertEquals(2, ForceDrained(scn, scn.GetLSCard("bunker"), true)); //test2
        scn = GetScenario();
        assertTrue(ForceDrained(scn, scn.GetLSStartingLocation(), false) > 0); //test3
    }

    @Test
    public void ComeHereYouBigCowardCancelsOpponentsForceRetrievalUnlessOpponentOccupiesTwoBattlegrounds() {
        var scn = GetScenario();
        for (var two : new boolean[] {false, true}) {
            scn = GetScenario();
            var edge = scn.GetLSCard("edge");
            var filler = scn.GetLSFiller(1);
            Setup(scn, two);
            scn.MoveCardsToLSHand(edge);
            scn.MoveCardsToTopOfLSLostPile(filler);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(edge);
            scn.LSChooseCard(scn.GetLSCard("luke"));
            scn.LSDecided(1);
            scn.PrepareLSDestiny(4);
            scn.PassAllResponses();
            scn.LSChooseYes();
            scn.PassAllResponses();
            assertEquals(two, filler.getZone() != Zone.LOST_PILE && filler.getZone() != Zone.TOP_OF_LOST_PILE);
        }
    }

    @Test
    public void ComeHereYouBigCowardIsImmuneToAlterOnlyIfYouOccupyBattleground() {
        var scn = GetScenario();
        var coward = scn.GetDSCard("coward");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetLSCard("alter");
        Setup(scn, false);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
