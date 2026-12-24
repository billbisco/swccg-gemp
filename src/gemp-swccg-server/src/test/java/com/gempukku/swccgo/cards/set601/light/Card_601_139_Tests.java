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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("reach", "601_139");
                    put("houjix", "2_50");
                    put("artoo", "10_2");
                    put("oldartoo", "2_14");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>()
                {{
                    put("presence", "1_240");
                    put("haveyou", "1_248");
                    put("maulstrikes", "12_153");
                    put("racks", "14_96");
                    put("droid", "14_80");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("maul", "11_54");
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
    public void DesperateReachStatsAndKeywordsAreCorrect() {
        /**
         * Title: Desperate Reach
         * Side: Light
         * Type: Interrupt
         * Subtype: Used
         * Uniqueness: Unrestricted
         * Destiny: 5
         * Icons: Cloud City Limited|Cloud City
         * Lore: If only someone had given Luke a hand.
         * Game Text: ▲ Houjix or [Reflections 2] R2-D2. OR Cancel Dark Jedi Presence, I Have You Now, or Maul
         *              Strikes. OR Place a card stacked on Droid Racks in opponent’s Lost Pile. OR If a lightsaber
         *              was just 'swung' during battle, it may not target again this battle.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("reach").getBlueprint();

        assertEquals("Desperate Reach", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DesperateReachTakesHoujixOrReflectionsTwoArtooIntoHand() {
        var scn = GetScenario();

        var reach = scn.GetLSCard("reach");
        var houjix = scn.GetLSCard("houjix");
        var artoo = scn.GetLSCard("artoo");
        var oldartoo = scn.GetLSCard("oldartoo");

        scn.StartGame();

        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(houjix, artoo, oldartoo);
        scn.LSPlayCard(reach, "Take");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(artoo);
        scn.PassAllResponses();
        assertInHand(artoo);
        assertInZone(Zone.USED_PILE, reach);
    }

    @Test
    public void DesperateReachPlacesCardStackedOnDroidRacksInOpponentsLostPile() {
        var scn = GetScenario();

        var reach = scn.GetLSCard("reach");
        var racks = scn.GetDSCard("racks");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(racks);
        scn.StackCardsOn(racks, droid);
        scn.MoveCardsToLSHand(reach);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(reach, "Droid Racks");
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, droid);
        assertInZone(Zone.USED_PILE, reach);
    }

    @Test
    public void DesperateReachCancelsIHaveYouNow() {
        var scn = GetScenario();

        var reach = scn.GetLSCard("reach");
        var luke = scn.GetLSCard("luke");
        var haveyou = scn.GetDSCard("haveyou");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(reach);
        scn.MoveCardsToDSHand(haveyou);
        scn.MoveCardsToLocation(marketplace, luke, vader);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPlayCard(haveyou);
        scn.PassForceUseResponses();
        scn.LSPlayCard(reach);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, haveyou);
        assertInZone(Zone.USED_PILE, reach);
    }

    @Test
    public void DesperateReachCancelsMaulStrikes() {
        var scn = GetScenario();

        var reach = scn.GetLSCard("reach");
        var maulstrikes = scn.GetDSCard("maulstrikes");

        scn.StartGame();

        scn.MoveCardsToLSHand(reach);
        scn.MoveCardsToDSHand(maulstrikes);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(maulstrikes);
        scn.PassForceUseResponses();
        scn.LSPlayCard(reach);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, maulstrikes);
        assertInZone(Zone.USED_PILE, reach);
    }

    @Test
    public void DesperateReachStopsLightsaberFromTargetingAgainThisBattle() {
        var scn = GetScenario();

        var reach = scn.GetLSCard("reach");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(reach);
        scn.MoveCardsToLocation(marketplace, luke, rebel, vader);
        scn.AttachCardsTo(vader, saber);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(rebel);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.PassResponses("HIT -");
        scn.PassResponses("FORFEIT_REDUCED");
        scn.PassResponses("Optional responses");
        scn.LSPlayCard(reach);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, reach);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(saber));
    }
}
