package com.gempukku.swccgo.cards.set1.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("proficiency", "1_54");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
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
    public void LightsaberProficiencyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("proficiency").getBlueprint();

        assertEquals("Lightsaber Proficiency", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void LightsaberProficiencyDeploysOnlyOnYourCharacterOfAbilityMoreThanTwoWithLightsaber() {
        var scn = GetScenario();
        //test1: Luke with a lightsaber
        //test2: Obi-Wan without one
        var proficiency = scn.GetLSCard("proficiency");
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, obi);
        scn.AttachCardsTo(luke, saber);
        scn.MoveCardsToLSHand(proficiency);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(proficiency);
        assertFalse(scn.LSHasCardChoiceAvailable(obi)); //test2
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, proficiency)); //test1
    }

    private void Setup(VirtualTableScenario scn) {
        var proficiency = scn.GetLSCard("proficiency");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.AttachCardsTo(luke, saber, proficiency);
    }

    @Test
    public void LightsaberProficiencyCharacterIsPowerPlusThreeInBattles() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();
        Setup(scn);
        scn.MoveCardsToLocation(site, trooper);
        assertEquals(3, scn.GetPower(luke));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertEquals(6, scn.GetPower(luke));
    }

    @Test
    public void LightsaberProficiencyCharacterMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        //test1: taken
        //test2: declined
        var proficiency = scn.GetLSCard("proficiency");
        var site = scn.GetLSStartingLocation();
        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        assertTrue(Offered(scn, VirtualTableScenario.LS, proficiency));
        scn.PassAllResponses();
        int drain = scn.GetForceDrainTotal(); //test2
        scn = GetScenario();
        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("proficiency")));
        scn.LSUseCardAction(scn.GetLSCard("proficiency"));
        scn.PassAllResponses();
        assertEquals(drain + 1, scn.GetForceDrainTotal()); //test1
    }

    @Test
    public void LightsaberProficiencyCharacterMayNotAddToForceDrainElsewhere() {
        var scn = GetScenario();
        var proficiency = scn.GetLSCard("proficiency");
        var obi = scn.GetLSCard("obi");
        Setup(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), obi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        assertFalse(Offered(scn, VirtualTableScenario.LS, proficiency));
    }

    @Test
    public void LightsaberProficiencyIsLostIfCharacterLosesLightsaber() {
        var scn = GetScenario();
        var proficiency = scn.GetLSCard("proficiency");
        var saber = scn.GetLSCard("saber");
        Setup(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), proficiency));
        scn.MoveOutOfPlay(saber);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, proficiency);
    }
}
