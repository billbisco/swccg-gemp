package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1102_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "1_152");
                    put("luke", "1_19");
                    put("binoculars", "1_35");
                    put("r2", "1_24");
                }},
                new HashMap<>() {{
                    put("detachment", "1102_44");
                    put("stormtrooper", "1_194");
                    put("lost1", "1_168");
                    put("lost2", "1_171");
                    put("lost3", "1_172");
                }},
                10, 10,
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
    public void SendADetachmentDownStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("detachment").getBlueprint();

        assertEquals("Send A Detachment Down", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SendADetachmentDownDeploysOnOpponentsStealableWeapon() {
        var scn = GetScenario();
        var detachment = scn.GetDSCard("detachment");
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke);
        scn.AttachCardsTo(luke, rifle);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        scn.MoveCardsToDSHand(detachment);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);

        assertTrue(scn.DSCardPlayAvailable(detachment));
        scn.DSPlayCard(detachment);
        scn.DSChooseCard(rifle);
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();

        assertEquals(rifle, detachment.getAttachedTo());
    }

    /** The Effect on Light's card at Chasm Walkway, targeting your Stormtrooper at Marketplace. */
    private VirtualTableScenario deployedOn(String key) {
        var scn = GetScenario();
        var card = scn.GetLSCard(key);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (key.equals("r2")) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
        } else {
            scn.AttachCardsTo(scn.GetLSCard("luke"), card);
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("detachment"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("detachment"));
        scn.DSChooseCard(card);
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        return scn;
    }

    /** The target reaches the Effect. */
    private void reached(VirtualTableScenario scn, boolean retrieve) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Retrieve 3 Force?");
        if (retrieve) {
            scn.DSChooseYes();
        } else {
            scn.DSChooseNo();
        }
        scn.PassAllResponses();
    }

    @Test
    public void SendADetachmentDownRetrievalMayBeDeclined() {
        var scn = deployedOn("binoculars");
        reached(scn, false);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("stormtrooper"), scn.GetLSCard("binoculars")));
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void SendADetachmentDownStealsADroidToYourSideOfTheSite() {
        var scn = deployedOn("r2");
        reached(scn, true);
        var r2 = scn.GetLSCard("r2");
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("detachment")));
        assertAtLocation(scn.GetLSStartingLocation(), r2);
        assertEquals(scn.DS, r2.getOwner());
    }

    @Test
    public void SendADetachmentDownDoesNotTargetATrooperAtTheSameLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("detachment"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("detachment")));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "1_152");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("droid", "1_5");
                }},
                new HashMap<>() {{
                    put("detachment", "1102_44");
                    put("stormtrooper", "1_194");
                    put("mate", "1_194");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** The Effect is on this Light Side card at the Cantina and targets the stormtrooper at Tatooine: Marketplace. */
    private VirtualTableScenario DeployedOn(String host) {
        var scn = GetScenarioWithOtherCards();
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke, scn.GetLSCard("droid"), scn.GetDSCard("mate"));
        scn.AttachCardsTo(luke, scn.GetLSCard("rifle"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.MoveCardsToDSHand(scn.GetDSCard("detachment"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("detachment"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("rifle"), scn.GetLSCard("droid")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(luke));
        scn.DSChooseCard(scn.GetLSCard(host));
        // A trooper at the same location may not be targeted
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("stormtrooper")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("mate")));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        return scn;
    }

    private void TargetReaches(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("stormtrooper"), scn.GetLSCard("cantina"));
        scn.PassAllResponsesUntil("Retrieve 3 Force?");
    }

    @Test
    public void SendADetachmentDownReachedByTargetStealsWeaponAddsTwoPowerAndRetrievesThreeForce() {
        var scn = DeployedOn("rifle");
        var trooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetLSCard("rifle");
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(scn.GetLSCard("luke"), rifle.getAttachedTo());
        TargetReaches(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(lost - 3, scn.GetDSLostPileCount());
        assertEquals(trooper, scn.GetDSCard("detachment").getAttachedTo());
        assertEquals(trooper, rifle.getAttachedTo());
        assertEquals(VirtualTableScenario.DS, rifle.getOwner());
        assertEquals(3, scn.GetPower(trooper));
        assertEquals(1, scn.GetPower(scn.GetDSCard("mate")));
    }
}
