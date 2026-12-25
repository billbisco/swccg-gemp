package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamberLS", "6_81"); // Jabba's Palace: Audience Chamber
                    put("otherLS", "6_82"); // Jabba's Palace: Entrance Cavern
                    put("speak", "6_55"); // I Must Be Allowed To Speak
                }},
                new HashMap<>() {{
                    put("bib", "225_1");
                    put("bargain", "7_233"); // No Bargain
                    put("chamberDS", "6_162"); // Jabba's Palace: Audience Chamber
                    put("jabba", "6_109"); // Jabba The Hutt
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BibFortunaStatsAreCorrect() {
        /**
         * Title: Bib Fortuna
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 3
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Virtual Set 25
         * Keywords: Leader
         * Species: Twilek
         * Persona: Bib
         * Set: Virtual Set 25
         * Lore: Twi'lek leader and majordomo of Jabba's palace. Succeeded Jabba's last majordomo, Naroon Cuthus. Plotting to kill Jabba.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bib").getBlueprint();

        assertEquals("Bib Fortuna", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Twi'lek leader and majordomo of Jabba's palace. Succeeded Jabba's last majordomo, Naroon Cuthus. Plotting to kill Jabba.", card.getLore());
        assertEquals(Species.TWILEK, card.getSpecies());
        assertTrue(card.hasPersona(Persona.BIB));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int CostTo(PhysicalCardImpl site, VirtualTableScenario scn) {
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSHand(scn.GetDSCard("bib"));
        scn.SkipToPhase(Phase.DEPLOY);
        int pile = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("bib"));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("bib"));
        return pile - scn.GetDSForcePileCount();
    }

    @Test
    public void BibFortunaDeploysFreeOnlyToOpponentsAudienceChamber() {
        //test1: opponent's Audience Chamber; test2: your own; test3: another [Jabba's Palace] site of opponent
        var scn = Start();
        assertEquals(0, CostTo(scn.GetLSCard("chamberLS"), scn)); //test1
        scn = Start();
        assertEquals(2, CostTo(scn.GetDSCard("chamberDS"), scn)); //test2
        scn = Start();
        assertEquals(2, CostTo(scn.GetLSCard("otherLS"), scn)); //test3
    }

    @Test
    public void BibFortunaWithJabbaIsStrongerAndMakesJabbaImmune() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bib"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jabba"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("bib")));
        assertFalse(FullyImmune(scn, scn.GetDSCard("jabba")));
        scn.MoveCardsToLocation(site, scn.GetDSCard("jabba"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("bib")));
        assertTrue(FullyImmune(scn, scn.GetDSCard("jabba")));
        assertFalse(FullyImmune(scn, scn.GetDSCard("bib")));
    }

    private boolean SpeakMayDeployAt(PhysicalCardImpl site, VirtualTableScenario scn, boolean bibThere) {
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(bibThere ? site : scn.GetDSStartingLocation(), scn.GetDSCard("bib"));
        scn.MoveCardsToLSHand(scn.GetLSCard("speak"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSDeployAvailable(scn.GetLSCard("speak"));
    }

    @Test
    public void BibFortunaAtAudienceChamberStopsIMustBeAllowedToSpeakTargetingIt() {
        //test1: Bib at Audience Chamber; test2: Bib elsewhere; test3: Bib at another site
        var scn = Start();
        assertFalse(SpeakMayDeployAt(scn.GetLSCard("chamberLS"), scn, true)); //test1
        scn = Start();
        assertTrue(SpeakMayDeployAt(scn.GetLSCard("chamberLS"), scn, false)); //test2
        scn = Start();
        assertTrue(SpeakMayDeployAt(scn.GetLSCard("otherLS"), scn, true)); //test3
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    @Test
    public void BibFortunaDeploysNoBargainFromReserveDeck() {
        var scn = GetScenario();
        var bib = scn.GetDSCard("bib");
        var bargain = scn.GetDSCard("bargain");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bib);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(bargain);
        scn.DSUseCardAction(bib, "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(bargain);
        scn.PassAllResponses();
        assertTrue(bargain.getZone().isInPlay());
    }
}
