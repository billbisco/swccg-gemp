package com.gempukku.swccgo.cards.set112.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_112_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ouneeta", "112_4");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("street", "7_291");
                    put("pass", "6_157");
                    put("pass2", "6_157");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("audience", "6_162");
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
    public void OuneeTaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ouneeta").getBlueprint();

        assertEquals("Ounee Ta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Setup(VirtualTableScenario scn) {
        var ouneeta = scn.GetLSCard("ouneeta");
        var luke = scn.GetLSCard("luke");
        var street = scn.GetDSCard("street");
        scn.StartGame();
        scn.MoveLocationToTable(street);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.MoveCardsToLSHand(ouneeta);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void OuneeTaMayImmediatelyTakeTopCardOfLostPileIntoHand() {
        var scn = GetScenario();
        var ouneeta = scn.GetLSCard("ouneeta");
        var luke = scn.GetLSCard("luke");
        Setup(scn);
        scn.LSPlayCard(ouneeta);
        assertTrue(Offered(scn, VirtualTableScenario.LS, ouneeta));
        scn.LSUseCardAction(ouneeta);
        scn.PassAllResponses();
        assertInHand(luke);
    }

    @Test
    public void OuneeTaMayDeclineToTakeTopCardOfLostPile() {
        var scn = GetScenario();
        var ouneeta = scn.GetLSCard("ouneeta");
        var luke = scn.GetLSCard("luke");
        Setup(scn);
        scn.LSPlayCard(ouneeta);
        assertTrue(Offered(scn, VirtualTableScenario.LS, ouneeta));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(ouneeta));
    }

    @Test
    public void OuneeTaYourCharactersAndVehiclesDeployForThreeLessAtOpponentsGenericSite() {
        var scn = GetScenario();
        //test1: a character of deploy 3 is free there
        //test2: full cost at a site that is not generic
        for (var generic : new boolean[] {true, false}) {
            scn = GetScenario();
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("street"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ouneeta"));
            scn.MoveCardsToLSHand(luke);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(luke);
            scn.LSChooseCard(generic ? scn.GetDSCard("street") : scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertEquals(generic ? 0 : 3, force - scn.GetLSForcePileCount()); //test1 test2
        }
    }

    @Test
    public void OuneeTaYourForceGenerationIsPlusOneAtOpponentsGenericSite() {
        var scn = GetScenario();
        //test1: Light Side generates 1 more
        //test2: Dark Side does not
        int[] light = new int[2], dark = new int[2];
        for (int i = 0; i < 2; ++i) {
            scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("street"));
            if (i == 1)
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ouneeta"));
            scn.SkipToLSTurn();
            light[i] = scn.LSActivateMaxForceAndPass();
            scn.SkipToDSTurn();
            dark[i] = scn.DSActivateMaxForceAndPass();
        }
        assertEquals(light[0] + 1, light[1]); //test1
        assertEquals(dark[0], dark[1]); //test2
    }

    @Test
    public void OuneeTaMakesNoneShallPassUniqueAndLostInterrupt() {
        var scn = GetScenario();
        //test1: goes to the Lost Pile when played
        //test2: a second copy may not be played that turn
        var ouneeta = scn.GetLSCard("ouneeta");
        var rebel = scn.GetLSCard("rebel");
        var pass = scn.GetDSCard("pass");
        var pass2 = scn.GetDSCard("pass2");
        var audience = scn.GetDSCard("audience");
        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLSSideOfTable(ouneeta);
        scn.MoveCardsToDSHand(pass, pass2);
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLSHand(rebel, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(audience);
        assertTrue(Offered(scn, VirtualTableScenario.DS, pass));
        scn.DSPlayCard(pass);
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertInHand(rebel);
        assertInZone(Zone.LOST_PILE, pass); //test1
        scn.DSPass();
        scn.LSDeployCard(luke);
        scn.LSChooseCard(audience);
        assertFalse(Offered(scn, VirtualTableScenario.DS, pass2)); //test2
    }

    @Test
    public void OuneeTaIsImmuneToAlter() {
        var scn = GetScenario();
        var ouneeta = scn.GetLSCard("ouneeta");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSSideOfTable(ouneeta);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
