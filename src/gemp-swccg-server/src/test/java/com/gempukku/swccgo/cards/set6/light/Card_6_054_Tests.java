package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wuher", "1_33");
                    put("luke", "1_19");
                    put("shuda", "6_54");
                    put("ls_chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");
                    put("bossk", "4_92");
                    put("trooper", "1_194");
                    put("trap", "6_159");
                    put("rancor", "6_170");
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
    public void BoShudaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shuda").getBlueprint();

        assertEquals("Bo Shuda", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void BoShudaStopsBattlesAndForceDrainsWhileYouHaveAnAlienAtAudienceChamber() {
        var scn = GetScenario();
        var shuda = scn.GetLSCard("shuda");
        var luke = scn.GetLSCard("luke");
        var wuher = scn.GetLSCard("wuher");
        var chamber = scn.GetDSCard("chamber");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, luke, bossk);
        scn.MoveCardsToLSHand(shuda, wuher);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(shuda);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamber, shuda));

        //test1: with only Luke here, a battle may be initiated by either player
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(chamber)); //test1

        //test2: with your alien here, no battle
        scn.MoveCardsToLocation(chamber, wuher);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(chamber)); //test2
    }

    @Test
    public void BoShudaStopsYourOwnForceDrainAtAudienceChamberOnlyWhileYourAlienIsHere() {
        var scn = GetScenario();
        var shuda = scn.GetLSCard("shuda");
        var luke = scn.GetLSCard("luke");
        var wuher = scn.GetLSCard("wuher");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, luke);
        scn.AttachCardsTo(chamber, shuda);
        scn.SkipToLSTurn(Phase.CONTROL);
        //test1: no alien, so a Force drain may take place
        assertTrue(scn.LSForceDrainAvailable(chamber)); //test1

        //test2: alien here, no Force drain
        scn.MoveCardsToLocation(chamber, wuher);
        scn.SkipToNextTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(chamber)); //test2
    }

    @Test
    public void BoShudaIsCanceledOnlyWhenOpponentOccupiesWithoutAnAlien() {
        var scn = GetScenario();
        var shuda = scn.GetLSCard("shuda");
        var wuher = scn.GetLSCard("wuher");
        var chamber = scn.GetDSCard("chamber");
        var bossk = scn.GetDSCard("bossk");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, wuher, bossk);
        scn.AttachCardsTo(chamber, shuda);
        scn.SkipToLSTurn(Phase.CONTROL);
        //test1: the opponent occupies with an alien
        assertTrue(scn.IsAttachedTo(chamber, shuda)); //test1

        //test2: the opponent occupies with a non-alien only
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk);
        scn.MoveCardsToLocation(chamber, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, shuda); //test2
    }
}
