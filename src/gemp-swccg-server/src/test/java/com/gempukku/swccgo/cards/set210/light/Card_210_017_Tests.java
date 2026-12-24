package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_210_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("business", "210_17"); // Jedi Business
                    put("ben", "15_9"); // Old Ben Kenobi, not [Episode I]
                    put("mace", "12_13"); // Mace Windu
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("anakin", "15_2"); // Anakin Skywalker
                    put("saber", "13_34"); // Obi-Wan's Lightsaber, [Episode I]
                    put("oldSaber", "1_157"); // Obi-Wan's Lightsaber, not [Episode I]
                    put("obiwan", "13_33"); // Obi-Wan Kenobi, Jedi Knight, [Episode I]
                    put("malastare", "12_77"); // Malastare
                    put("espa", "11_43"); // Tatooine: Mos Espa
                    put("club", "200_57"); // Coruscant: Night Club
                    put("hoth", "3_55"); // Hoth
                }},
                new HashMap<>() {{
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JediBusinessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("business").getBlueprint();
        assertEquals("Jedi Business", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("business"));
        return scn;
    }

    @Test
    public void JediBusinessMakesJediLostExceptEpisodeOne() {
        var scn = GetPreparedScenario();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ben"), scn.GetLSCard("mace"), scn.GetLSCard("anakin"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("ben"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mace"), scn.GetLSCard("anakin"));
    }

    @Test
    public void JediBusinessMakesQuiGonDeployForOneLess() {
        var scn = GetPreparedScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("quigon"), scn.GetLSCard("mace"));
        assertEquals(7, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("quigon")), scn.epsilon);
        assertEquals(6, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("mace")), scn.epsilon);
    }

    /** The attrition below which the character is immune. */
    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void JediBusinessMakesMaceImmuneToAttritionUnlessWithAnakinOrVader() {
        var scn = GetPreparedScenario();
        var mace = scn.GetLSCard("mace");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, mace, scn.GetDSCard("fett"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("anakin"));
        assertEquals(Float.MAX_VALUE, AttritionImmunity(scn, mace), scn.epsilon);
        assertNotEquals(Float.MAX_VALUE, AttritionImmunity(scn, scn.GetLSCard("anakin")), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        assertEquals(0, AttritionImmunity(scn, mace), scn.epsilon);
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("anakin"));
        assertEquals(0, AttritionImmunity(scn, mace), scn.epsilon);
    }

    /** Light Side's deploy phase with everything that may be deployed in Reserve Deck and Obi-Wan on table. */
    private void EnterDeployPhase(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String name : new String[] {"saber", "oldSaber", "malastare", "espa", "club", "hoth"}) {
            if (scn.GetLSCard(name).getZone() != Zone.LOCATIONS && scn.GetLSCard(name).getZone() != Zone.ATTACHED)
                scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard(name));
        }
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void JediBusinessDeploysEpisodeOneLightsaberOrLocationOncePerTurn() {
        var scn = GetPreparedScenario();
        //test1: only an [Episode I] lightsaber
        //test2: one choice per turn
        //test3: again next turn
        var business = scn.GetLSCard("business");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        EnterDeployPhase(scn);
        scn.LSUseCardAction(business, "Deploy a lightsaber");
        assertTrue(LSMayChoose(scn, saber)); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("oldSaber"))); //test1
        scn.LSChooseCard(saber);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(obiwan))
            scn.LSChooseCard(obiwan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obiwan, saber));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(business)); //test2
        EnterDeployPhase(scn);
        assertTrue(scn.LSCardActionAvailable(business, "Deploy a lightsaber")); //test3
        assertTrue(scn.LSCardActionAvailable(business, "Deploy location")); //test3
    }

    @Test
    public void JediBusinessDeploysMalastareMosEspaOrNightClubOncePerGame() {
        var scn = GetPreparedScenario();
        var business = scn.GetLSCard("business");
        EnterDeployPhase(scn);
        scn.LSUseCardAction(business, "Deploy location");
        assertTrue(LSMayChoose(scn, scn.GetLSCard("malastare")));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("espa")));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("club")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("hoth")));
        scn.LSChooseCard(scn.GetLSCard("malastare"));
        if (scn.LSDecisionAvailable("side"))
            scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("malastare"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(business));
        EnterDeployPhase(scn);
        assertTrue(scn.LSCardActionAvailable(business, "Deploy a lightsaber"));
        assertFalse(scn.LSCardActionAvailable(business, "Deploy location"));
    }
}
