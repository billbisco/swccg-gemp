package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_199_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rogue", "2_76");
                }},
                new HashMap<>() {{
                    put("rr", "7_199");
                    put("stick", "1_315");
                    put("bantha", "1_307");
                    put("bantha2", "1_307");
                    put("weequay", "6_130");
                    put("jundland", "1_293");
                    put("vader", "1_168");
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
    public void RRuruurrrStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rr").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TUSKEN_RAIDER, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RRuruurrrDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var rr = scn.GetDSCard("rr");

        scn.StartGame();
        scn.MoveCardsToDSHand(rr);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(rr);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void RRuruurrrIsPowerPlusThreeWhileArmedWithGaderffiiStick() {
        var scn = GetScenario();
        var rr = scn.GetDSCard("rr");
        var stick = scn.GetDSCard("stick");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rr);
        assertEquals(1, scn.GetPower(rr));
        scn.AttachCardsTo(rr, stick);
        assertEquals(1 + 3, scn.GetPower(rr));
    }

    @Test
    public void RRuruurrrAddsTwoToPowerAndForfeitOfYourBanthasWherePresent() {
        var scn = GetScenario();
        //test1: your bantha present
        //test2: your bantha elsewhere and the opponent's bantha get nothing
        var rogue = scn.GetLSCard("rogue");
        var rr = scn.GetDSCard("rr");
        var bantha = scn.GetDSCard("bantha");
        var bantha2 = scn.GetDSCard("bantha2");
        var jundland = scn.GetDSCard("jundland");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(site, bantha, rogue);
        scn.MoveCardsToLocation(jundland, bantha2);
        int power = scn.GetPower(bantha);
        int roguePower = scn.GetPower(rogue);
        int rogueForfeit = scn.GetForfeit(rogue);
        scn.MoveCardsToLocation(site, rr);
        assertEquals(power + 2, scn.GetPower(bantha)); //test1
        assertEquals(3 + 2, scn.GetForfeit(bantha));
        assertEquals(power, scn.GetPower(bantha2)); //test2
        assertEquals(3, scn.GetForfeit(bantha2));
        assertEquals(roguePower, scn.GetPower(rogue));
        assertEquals(rogueForfeit, scn.GetForfeit(rogue));
    }

    @Test
    public void RRuruurrrDoesNotImproveBanthasWhileAWeequayIsAtRelatedSite() {
        var scn = GetScenario();
        //test1: no bonus with a Weequay at a related site
        //test2: a Weequay at the same site does not stop it
        var rr = scn.GetDSCard("rr");
        var bantha = scn.GetDSCard("bantha");
        var weequay = scn.GetDSCard("weequay");
        var jundland = scn.GetDSCard("jundland");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(site, bantha, rr);
        int power = scn.GetPower(bantha);
        scn.MoveCardsToLocation(jundland, weequay);
        assertEquals(power - 2, scn.GetPower(bantha)); //test1
        assertEquals(3, scn.GetForfeit(bantha));
        scn.MoveCardsToLocation(site, weequay);
        assertEquals(power, scn.GetPower(bantha)); //test2
        assertEquals(3 + 2, scn.GetForfeit(bantha));
    }

    @Test
    public void RRuruurrrAddsOneBattleDestinyWhenRidingABantha() {
        var scn = GetScenario();
        //test1: Vader gives one draw and RR'uruurrr riding adds another
        var luke = scn.GetLSCard("luke");
        var rr = scn.GetDSCard("rr");
        var bantha = scn.GetDSCard("bantha");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bantha, vader, luke);
        scn.BoardAsPilot(bantha, rr);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void RRuruurrrDoesNotAddBattleDestinyWhenNotRidingTheBantha() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rr = scn.GetDSCard("rr");
        var bantha = scn.GetDSCard("bantha");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bantha, rr, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
