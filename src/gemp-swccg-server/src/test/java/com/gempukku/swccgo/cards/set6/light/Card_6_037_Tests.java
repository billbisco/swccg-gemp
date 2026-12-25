package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_6_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_37");
                    put("yarkora", "6_46");
                    put("chamber", "6_81");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("greedo", "2_89");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                60, 60,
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
    public void SaeltMaraeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Saelt-Marae", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, PhysicalCardImpl opponent) {
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card, rebel, opponent);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsite);
    }

    @Test
    public void SaeltMaraePeeksAtTopCardOfAnyReserveDeckForThreeForce() {
        var scn = GetScenario();
        var greedo = scn.GetDSCard("greedo");
        var card = scn.GetLSCard("card");

        battle(scn, greedo);
        int force = scn.GetLSForcePileCount();
        var top = scn.GetTopOfDSReserveDeck();
        scn.LSUseCardAction(card, "Peek");
        scn.LSChooseCard(top);
        scn.PassAllResponses();
        scn.LSExpectDecision("Top card of Dark Side Player's Reserve Deck");
        scn.LSDismissRevealedCards();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(top, scn.GetTopOfDSReserveDeck());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void SaeltMaraeMayNotPeekWithoutAnOpponentsAlienPresent() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetLSCard("card");

        battle(scn, trooper);
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void SaeltMaraeOtherYarkoraArePowerAndForfeitPlusTwoWhileAtAudienceChamber() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();
        var yarkora = scn.GetLSCard("yarkora");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, card);
        scn.MoveCardsToLocation(lsite, yarkora);
        assertEquals(3, scn.GetPower(yarkora));
        assertEquals(4, scn.GetForfeit(yarkora));
        assertEquals(2, scn.GetPower(card));
        scn.MoveCardsToLocation(dsite, card);
        assertEquals(1, scn.GetPower(yarkora));
        assertEquals(2, scn.GetForfeit(yarkora));
    }
}
