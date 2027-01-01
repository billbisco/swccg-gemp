package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("loci", "11_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("dengar", "4_100");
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
    public void LociRosenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("loci").getBlueprint();

        assertEquals("Loci Rosen", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void HoldThreeCards(VirtualTableScenario scn) {
        var loci = scn.GetLSCard("loci");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");
        var dengar = scn.GetDSCard("dengar");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), loci);
        scn.MoveCardsToDSHand(vader, bossk, dengar);
    }

    @Test
    public void LociRosenAddsNumberOfCardsInOpponentsHandToPowerInBattleAtSite() {
        var scn = GetScenario();
        //test1: not outside a battle
        //test2: three cards in hand
        var loci = scn.GetLSCard("loci");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), loci, luke, vader);
        scn.MoveCardsToDSHand(bossk, dengar, scn.GetDSFiller(1));
        assertEquals(0, scn.GetPower(loci)); //test1
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(scn.GetDSHandCount(), scn.GetPower(loci)); //test2
        assertEquals(3, scn.GetPower(loci));
    }

    @Test
    public void LociRosenOpponentMayPlaceAnyNumberOfCardsFromHandInUsedPileDuringYourDeployPhase() {
        var scn = GetScenario();
        var loci = scn.GetLSCard("loci");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");
        var dengar = scn.GetDSCard("dengar");

        HoldThreeCards(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.DSUseCardAction(loci, "Place cards from hand");
        scn.DSChooseCard(bossk);
        scn.PassAllResponses();
        scn.DSChooseCard(dengar);
        scn.PassAllResponses();
        scn.DSDecline();
        scn.PassAllResponses();
        assertInHand(vader);
        assertTrue(scn.GetDSUsedPile().contains(bossk));
        assertTrue(scn.GetDSUsedPile().contains(dengar));
    }

    @Test
    public void LociRosenOpponentMayNotPlaceCardsInUsedPileInOtherPhases() {
        var scn = GetScenario();
        //test1: your control phase
        //test2: the opponent's own deploy phase
        var loci = scn.GetLSCard("loci");

        HoldThreeCards(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(loci)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(loci)); //test1
    }
}
