package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_023_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hour", "219_48");
                put("lothal", "219_38");
                put("tarkintown", "219_42");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("tarkintown"));
        }
    };

    private static final StartingSetup HourWithFrigate = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hour", "219_48");
                put("lothal", "219_38");
                put("tarkintown", "219_42");
                put("temple", "219_41");
                put("frigate", "9_51");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("tarkintown"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("sacrifice", "227_23");
                    put("kanan", "203_6");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("temple", "219_41");
                    put("jawa", "1_12");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("ponda", "1_190");
                    put("mara", "110_9");
                }},
                10,
                10,
                LSStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SacrificeForSomethingBiggerStatsAndKeywordsAreCorrect() {
        /**
         * Title: Sacrifice For Something Bigger
         * Side: Light
         * Type: Effect
         * Subtype: Front
         * Uniqueness: Unique
         * Destiny: 0
         * Lore: When a Jedi dies, the spirit spreads through the Force and touches the living.
         * Game Text: (Front): If Zero Hour on table, deploy on table. Once per game, may ▼ Kanan. If Kanan just
         *              lost, place him out of play, relocate this Effect to a Lothal site, and flip this card.
         *              [Immune to Alter] Back: Moves like a character at normal use of the Force. Where present,
         *              your Rebels gain Phoenix Squadron, your total power is +3, and opponent's immunity to
         *              attrition is canceled. If a Dark Jedi (or two Imperials) control this location, place this
         *              Effect out of play. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("sacrifice").getBlueprint();

        assertEquals("Sacrifice For Something Bigger", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SacrificeForSomethingBiggerBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: Sacrifice For Something Bigger
         * Side: Light
         * Type: Effect
         * Subtype: Front
         * Uniqueness: Unique
         * Destiny: 0
         * Lore: When a Jedi dies, the spirit spreads through the Force and touches the living.
         * Game Text: (Front): If Zero Hour on table, deploy on table. Once per game, may ▼ Kanan. If Kanan just
         *              lost, place him out of play, relocate this Effect to a Lothal site, and flip this card.
         *              [Immune to Alter] Back: Moves like a character at normal use of the Force. Where present,
         *              your Rebels gain Phoenix Squadron, your total power is +3, and opponent's immunity to
         *              attrition is canceled. If a Dark Jedi (or two Imperials) control this location, place this
         *              Effect out of play. [Immune to Alter]
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("sacrifice").getOtherSideBlueprint();

        assertEquals("Sacrifice For Something Bigger", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EFFECT, card.getCardCategory());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    protected VirtualTableScenario GetStartingInterruptScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("sacrifice", "227_23");
                }},
                new HashMap<>()
                {{
                }},
                10,
                10,
                HourWithFrigate,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SacrificeForSomethingBiggerDeploysAtStartOfGameWithZeroHour() {
        var scn = GetStartingInterruptScenario();

        var sacrifice = scn.GetLSCard("sacrifice");

        scn.StartGame();

        scn.LSChooseCard(scn.GetLSCard("frigate"));
        //up to three Effects: the player chooses, and may choose none
        for (int i = 0; i < 10 && !scn.LSHasCardChoiceAvailable(sacrifice); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSChooseCard(sacrifice);
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, sacrifice);
        assertFalse(sacrifice.isFlipped());
    }

    @Test
    public void SacrificeForSomethingBiggerDeploysKananFromReserveDeckOncePerGame() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var kanan = scn.GetLSCard("kanan");
        var tarkintown = scn.GetLSCard("tarkintown");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(sacrifice);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(kanan);
        scn.LSUseCardAction(sacrifice);
        scn.LSChooseCard(kanan);
        scn.LSChooseCard(tarkintown);
        scn.PassAllResponses();
        assertAtLocation(tarkintown, kanan);
        //once per game, even if he is back in Reserve Deck
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(sacrifice));
        scn.MoveCardsToTopOfOwnReserveDeck(kanan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(kanan);
        assertFalse(scn.LSCardActionAvailable(sacrifice));
    }

    @Test
    public void SacrificeForSomethingBiggerRelocatesFlipsAndPlacesKananOutOfPlayWhenHeIsLost() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var kanan = scn.GetLSCard("kanan");
        var tarkintown = scn.GetLSCard("tarkintown");
        var temple = scn.GetLSCard("temple");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(sacrifice);
        scn.MoveLocationToTable(temple);
        scn.MoveCardsToLocation(tarkintown, kanan, vader, trooper);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tarkintown);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(kanan);
        scn.PassAllResponses();
        scn.LSChooseCard(kanan);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, kanan);
        assertTrue(scn.LSHasCardChoicesAvailable(tarkintown, temple));
        scn.LSChooseCard(temple);
        scn.PassAllResponses();
        assertAtLocation(temple, sacrifice);
        assertTrue(sacrifice.isFlipped());
    }

    @Test
    public void SacrificeForSomethingBiggerStaysWhenAnotherRebelIsLost() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var tarkintown = scn.GetLSCard("tarkintown");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(sacrifice);
        scn.MoveCardsToLocation(tarkintown, rebel, vader);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tarkintown);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(rebel);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, rebel);
        assertInZone(Zone.SIDE_OF_TABLE, sacrifice);
        assertFalse(sacrifice.isFlipped());
    }

    private void PlaceBackSideAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var sacrifice = scn.GetLSCard("sacrifice");
        scn.MoveCardsToLocation(site, sacrifice);
        scn.gameState().flipCard(scn.game(), sacrifice, true);
    }

    @Test
    public void SacrificeForSomethingBiggerBackGivesYourRebelsPhoenixSquadronWherePresent() {
        var scn = GetScenario();

        var tarkintown = scn.GetLSCard("tarkintown");
        var temple = scn.GetLSCard("temple");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();

        scn.MoveLocationToTable(temple);
        scn.MoveCardsToLocation(tarkintown, rebel, jawa);
        scn.MoveCardsToLocation(temple, luke);
        PlaceBackSideAt(scn, tarkintown);
        assertTrue(scn.HasKeyword(rebel, Keyword.PHOENIX_SQUADRON));
        assertFalse(scn.HasKeyword(jawa, Keyword.PHOENIX_SQUADRON));
        assertFalse(scn.HasKeyword(luke, Keyword.PHOENIX_SQUADRON));
    }

    @Test
    public void SacrificeForSomethingBiggerBackAddsThreeToYourTotalPowerAndCancelsOpponentsImmunity() {
        var scn = GetScenario();

        var tarkintown = scn.GetLSCard("tarkintown");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(tarkintown, rebel, luke, vader);
        //test1: Vader is immune to attrition until the Effect is here
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader) > 0);
        PlaceBackSideAt(scn, tarkintown);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        //test2: total power
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(tarkintown);
        scn.PassAllResponses();
        assertEquals(scn.GetPower(rebel) + scn.GetPower(luke) + 3, scn.GetLSTotalPower());
        assertEquals(scn.GetPower(vader), scn.GetDSTotalPower());
    }

    @Test
    public void SacrificeForSomethingBiggerBackMovesLikeCharacterForOneForce() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var tarkintown = scn.GetLSCard("tarkintown");
        var temple = scn.GetLSCard("temple");

        scn.StartGame();

        scn.MoveLocationToTable(temple);
        PlaceBackSideAt(scn, tarkintown);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(sacrifice, temple);
        scn.PassAllResponses();
        assertAtLocation(temple, sacrifice);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void SacrificeForSomethingBiggerBackIsPlacedOutOfPlayWhenDarkJediControls() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var tarkintown = scn.GetLSCard("tarkintown");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(tarkintown, rebel, vader);
        PlaceBackSideAt(scn, tarkintown);
        //test1: not while you are there
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(tarkintown, sacrifice);
        //test2: a Dark Jedi controls
        scn.MoveCardsToLSHand(rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.OUT_OF_PLAY, sacrifice);
    }

    @Test
    public void SacrificeForSomethingBiggerBackIsPlacedOutOfPlayWhenTwoImperialsControl() {
        var scn = GetScenario();

        var sacrifice = scn.GetLSCard("sacrifice");
        var tarkintown = scn.GetLSCard("tarkintown");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        PlaceBackSideAt(scn, tarkintown);
        //test1: one Imperial and an alien
        scn.MoveCardsToLocation(tarkintown, trooper, ponda);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(tarkintown, sacrifice);
        //test2: two Imperials
        scn.MoveCardsToLocation(tarkintown, trooper2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.OUT_OF_PLAY, sacrifice);
    }

    @Test
    public void SacrificeForSomethingBiggerMayDeployLaterInTheGameWithZeroHour() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var hour = scn.GetLSCard("hour");
        scn.StartGame();
        scn.MoveCardsToLSHand(sacrifice);
        scn.MoveCardsToLSHand(hour);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(sacrifice));
        scn.MoveCardsToLSSideOfTable(hour);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sacrifice);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, sacrifice);
        assertFalse(sacrifice.isFlipped());
    }
}
