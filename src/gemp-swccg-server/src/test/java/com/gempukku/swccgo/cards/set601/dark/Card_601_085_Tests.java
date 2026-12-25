package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_601_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("gift", "601_85");
                    put("hatred", "13_65");
                    put("rack", "1_211");
                    put("unleashed", "1240_41");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("detonator", "6_179");
                    put("back", "1_272");
                    put("galen", "601_81");
                    put("bossk", "4_92");
                }},
                20,
                20,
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
    public void GiftOfTheMasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gift").getBlueprint();

        assertEquals("Gift Of The Master", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GiftOfTheMasterDeploysOnTableUnlessDeepHatredOnTable() {
        var scn = GetScenario();
        var gift = scn.GetDSCard("gift");
        var hatred = scn.GetDSCard("hatred");

        //test1: Deep Hatred on table; test2: deploys; test3: immune to Alter
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hatred);
        scn.MoveCardsToDSHand(gift);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(gift)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("gift"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("gift"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("gift")); //test2
        assertTrue(scn.GetDSCard("gift").getBlueprint().isImmuneToCardTitle(Title.Alter)); //test3
    }

    @Test
    public void GiftOfTheMasterDeploysBlasterRackOrTheForceUnleashedFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var gift = scn.GetDSCard("gift");
        var rack = scn.GetDSCard("rack");
        var unleashed = scn.GetDSCard("unleashed");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");

        //test1: only those two; test2: deployed; test3: once
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(gift);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(rack, unleashed, vader, blaster);
        scn.DSUseCardAction(gift, "Deploy Blaster Rack");
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(rack);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, rack); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(gift, "Deploy Blaster Rack")); //test3
    }

    @Test
    public void GiftOfTheMasterLosesOneForceToDeployCharacterWeaponFromLostPile() {
        var scn = GetScenario();
        var gift = scn.GetDSCard("gift");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var detonator = scn.GetDSCard("detonator");
        var bossk = scn.GetDSCard("bossk");
        var dsSite = scn.GetDSStartingLocation();

        //test1: loses 1 Force; test2: not Thermal Detonator; test3: weapon deployed at its own cost; test4: once
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(gift);
        scn.MoveCardsToLocation(dsSite, trooper, bossk);
        scn.MoveCardsToTopOfDSLostPile(blaster, detonator);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetDSLostPileCount();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(gift, "Deploy a weapon");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test1
        assertEquals(1, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(blaster);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, blaster)); //test3
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test3
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(gift, "Deploy a weapon")); //test4
    }

    private boolean EmpiresBackRetrievesGalen(boolean giftOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (giftOnTable) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gift"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("galen"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("ontrol");
        scn.DSPlayCard(scn.GetDSCard("back"), "Retrieve");
        scn.PassAllResponses();
        return scn.DSDecisionAvailable("Choose card to retrieve") && scn.DSGetSelectableCount() == 1;
    }

    @Test
    public void GiftOfTheMasterVaderOnTheEmpiresBackMayBeTreatedAsGalen() {
        assertFalse(EmpiresBackRetrievesGalen(false));
        assertTrue(EmpiresBackRetrievesGalen(true));
    }
}
