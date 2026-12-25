package com.gempukku.swccgo.cards.set6.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("beedo", "6_97");
                    put("greedo", "2_89");
                    put("rodian", "2_104");
                    put("greeata", "7_179");
                    put("chamber", "6_162");
                    put("trooper", "1_194");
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
    public void BeedoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("beedo").getBlueprint();

        assertEquals("Beedo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void BeedoDeploysForThreeForce() {
        var scn = GetScenario();
        var beedo = scn.GetDSCard("beedo");

        scn.StartGame();
        scn.MoveCardsToDSHand(beedo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(beedo);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void BeedoReplacesAnotherMaleRodianForFree() {
        var scn = GetScenario();
        var beedo = scn.GetDSCard("beedo");
        var greedo = scn.GetDSCard("greedo");
        var greeata = scn.GetDSCard("greeata");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, greedo, greeata);
        scn.MoveCardsToDSHand(beedo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(beedo, "eplace");
        scn.DSChooseCard(site);
        assertTrue(scn.DSHasCardChoiceNotAvailable(greeata));
        scn.DSChooseCard(greedo);
        scn.PassAllResponses();
        assertAtLocation(site, beedo, greeata);
        assertInZone(Zone.USED_PILE, greedo);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BeedoAddsTwoToPowerOfYourRodiansWhileAtAudienceChamber() {
        var scn = GetScenario();
        var beedo = scn.GetDSCard("beedo");
        var greeata = scn.GetDSCard("greeata");
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), beedo, greeata, trooper);
        assertEquals(2, scn.GetPower(beedo));
        scn.MoveCardsToLocation(chamber, beedo);
        assertEquals(4, scn.GetPower(beedo));
        assertEquals(4, scn.GetPower(greeata));
        assertEquals(1, scn.GetPower(trooper));
    }

    private boolean threatenedHanIsLost(VirtualTableScenario scn, boolean addTwo) {
        var beedo = scn.GetDSCard("beedo");
        var greedo = scn.GetDSCard("greedo");
        var chamber = scn.GetDSCard("chamber");
        var han = scn.GetLSCard("han");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, greedo, han);
        scn.MoveCardsToLocation(chamber, beedo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        //5 + ability of 1 is not more than 6; with 2 more it is
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(greedo);
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassResponses("COST_TO");
        scn.PassResponses("ABOUT_TO");
        scn.LSPass();
        if (addTwo) {
            scn.DSUseCardAction(beedo, "Add 2");
        }
        scn.PassAllResponses();
        return han.getZone() == Zone.LOST_PILE || han.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void BeedoMayAddTwoToGreedosThreatenDestiny() {
        var scn = GetScenario();
        assertTrue(threatenedHanIsLost(scn, true));
        assertFalse(threatenedHanIsLost(GetScenario(), false));
    }
}
