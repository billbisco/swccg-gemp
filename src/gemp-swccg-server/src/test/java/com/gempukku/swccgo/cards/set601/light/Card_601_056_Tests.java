package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_601_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("draw", "601_56");
                    put("draw2", "601_56");
                    put("strength", "13_24");
                    put("luke", "1_19");
                    put("kenobi", "1_21");
                    put("saber", "1_155");
                    put("rifle", "1_152");
                    put("grenade", "3_73");
                    put("saitorr", "601_58");
                    put("oldsaitorr", "1_64");
                    put("shipgun", "1_161");
                    put("landspeeder", "1_151");
                    put("rebel", "1_28");
                }},
                new HashMap<>()
                {{
                    put("skiff", "6_173");
                    put("trooper", "1_194");
                    put("dssaber", "1_314");
                    put("vader", "1_168");
                    put("dewback", "7_312");
                }},
                10,
                10,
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
    public void QuickDrawStatsAndKeywordsAreCorrect() {
        /**
         * Title: Quick Draw
         * Side: Light
         * Type: Effect
         * Uniqueness: Unrestricted
         * Destiny: 3
         * Icons: Dagobah
         * Lore: It’s high noon on Dagobah, his droid’s reined in and Luke’s got a fistful of credits.
         * Game Text: Unless Inner Strength on table, deploy on table. Your lightsabers may target vehicles using 1
         *              Force (each destiny draw is -2). Once per turn, may lose 1 Force to deploy a character weapon
         *              (except a grenade) from Lost Pile. Once per turn, may ▼ [Virtual Block 1] Sai'torr Kal Fas
         *              (V) (Virtual Block 1){{!}}Sai'torr Kal Fas. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("draw").getBlueprint();

        assertEquals("Quick Draw", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void QuickDrawDeploysUnlessInnerStrengthOnTable() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var strength = scn.GetLSCard("strength");

        scn.StartGame();

        scn.MoveCardsToLSHand(draw);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(draw));
        scn.LSPass();
        scn.DSPass();
        scn.MoveCardsToLSSideOfTable(strength);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(draw));
    }

    @Test
    public void QuickDrawLetsYourLightsabersTargetVehiclesForOneForceWithDestinyMinusTwo() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var skiff = scn.GetDSCard("skiff");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(draw);
        scn.MoveCardsToLocation(marketplace, luke, trooper, skiff, vader);
        scn.BoardAsPilot(skiff, trooper);
        scn.AttachCardsTo(luke, saber);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(3, scn.GetManeuver(skiff));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(saber);
        assertTrue(scn.LSHasCardChoicesAvailable(skiff, vader));
        scn.LSChooseCard(skiff);
        scn.PassForceUseResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        //each destiny draw is -2: 3 and 4 make a total of 3, not more than maneuver 3
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertFalse(skiff.isHit());
    }

    @Test
    public void QuickDrawDoesNotChangeLightsaberTargetingCharacters() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var trooper = scn.GetDSCard("trooper");
        var skiff = scn.GetDSCard("skiff");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(draw);
        scn.MoveCardsToLocation(marketplace, luke, trooper, skiff, vader);
        scn.AttachCardsTo(luke, saber);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(vader);
        scn.PassForceUseResponses();
        //4 and 3 are more than defense value 6
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        assertTrue(vader.isHit());
    }

    @Test
    public void QuickDrawDoesNotLetLightsabersTargetVehiclesWhenNotOnTable() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var trooper = scn.GetDSCard("trooper");
        var skiff = scn.GetDSCard("skiff");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, luke, trooper, skiff, vader);
        scn.AttachCardsTo(luke, saber);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.LSUseCardAction(saber);
        assertFalse(scn.LSHasCardChoiceAvailable(skiff));
    }

    @Test
    public void QuickDrawDoesNotLetOpponentsLightsaberTargetVehicles() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var dssaber = scn.GetDSCard("dssaber");
        var skiff = scn.GetDSCard("skiff");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(draw);
        scn.MoveCardsToLocation(marketplace, luke, vader, scn.GetLSCard("landspeeder"));
        scn.AttachCardsTo(vader, dssaber);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(dssaber);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("landspeeder")));
    }

    @Test
    public void QuickDrawLosesOneForceToDeployCharacterWeaponFromLostPileOncePerTurn() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var rebel = scn.GetLSCard("rebel");
        var rifle = scn.GetLSCard("rifle");
        var grenade = scn.GetLSCard("grenade");
        var shipgun = scn.GetLSCard("shipgun");
        var saber = scn.GetLSCard("saber");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(draw);
        scn.MoveCardsToLocation(marketplace, rebel);
        scn.MoveCardsToTopOfOwnLostPile(rifle, grenade, shipgun);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(draw, "Deploy weapon");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        //not a grenade or a starship weapon
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rebel, rifle));
        assertEquals(3, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(draw, "Deploy weapon"));
    }

    @Test
    public void QuickDrawDeploysBlockOneSaitorrKalFasOncePerTurn() {
        var scn = GetScenario();

        var draw = scn.GetLSCard("draw");
        var saitorr = scn.GetLSCard("saitorr");
        var oldsaitorr = scn.GetLSCard("oldsaitorr");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(draw);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(saitorr, oldsaitorr);
        scn.LSUseCardAction(draw, "Deploy Sai");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(saitorr);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, saitorr);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(draw, "Deploy Sai"));
    }
}
