package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_067_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hunt", "221_67");
                put("chaleydonia", "221_53");
                put("center", "221_54");
                put("cylinders", "211_53");
                put("run", "221_65");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
            scn.LSChooseCard(scn.GetLSCard("chaleydonia"));
        }
    };

    private static final StartingSetup HuntAloneStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hunt", "221_67");
                put("chaleydonia", "221_53");
                put("center", "221_54");
                put("cylinders", "211_53");
                put("run", "221_65");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    private static final StartingSetup AgentsStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29");
                put("city", "7_277");
                put("coruscant", "7_275");
                put("xizor", "10_45");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("supply", "221_74");
                    put("assembly", "221_48");
                    put("luke", "1_19");
                    put("artoo", "2_14");
                    put("trooper", "210_9");
                    put("trooper2", "210_9");
                    put("trooper3", "210_9");
                    put("trooper4", "210_9");
                    put("cody", "200_6");
                    put("rebel", "1_28");
                    put("mace", "12_13");
                    put("anakin", "200_2");
                    put("cruiser", "12_91");
                    put("nudj", "4_5");
                    put("swamp", "7_128");
                }},
                new HashMap<>()
                {{
                    put("grievous", "203_27");
                    put("vader", "1_168");
                    put("escape", "13_78");
                    put("tusken", "1_196");
                }},
                25,
                25,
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
    public void HuntForTheDroidGeneralStatsAndKeywordsAreCorrect() {
        /**
         * Title: Hunt For The Droid General
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Icons: Clone Army
         * Game Text: 0 side — Hunt For The Droid General
         * *
         * * Deploy a [Clone Army] battleground, Clone Command Center (to same planet), Cloning Cylinders, and
         *              Grievous Will Run And Hide. For remainder of game, you may not deploy non-[Episode I] cards
         *              with ability. [Reflections II] objectives target Anakin instead of Luke. Your Destiny is
         *              suspended. Jedi gain [Pilot] skill. Your [Episode I] sites are immune to No Escape. At end of
         *              opponent’s turn, if you occupy more battlegrounds than opponent, opponent loses 1 Force. Flip
         *              this card if Grievous Will Run And Hide here unless Grievous alone at a battleground.
         * *
         * * 7 side — He’s A Coward
         * *
         * * While this side up, your Force drains are +1 where you have a clone with a Jedi or Padawan. X = number
         *              of battlegrounds your [Clone Army] cards occupy. If you just initiated a battle: peek at the
         *              top card of your Reserve Deck or Used Pile (may take it into hand or place it on bottom of
         *              Reserve Deck), then if X > 1, retrieve a [Clone Army] card into hand, then if X > 2, your
         *              clone may make a regular move (using landspeed for free) to the battle location. Flip this
         *              card if Grievous Will Run And Hide at a battleground or Grievous alone at a battleground.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("hunt").getBlueprint();

        assertEquals("Hunt For The Droid General", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HuntForTheDroidGeneralBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: He's A Coward
         * Side: Light
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Icons: Clone Army
         * Game Text: 0 side — Hunt For The Droid General
         * *
         * * Deploy a [Clone Army] battleground, Clone Command Center (to same planet), Cloning Cylinders, and
         *              Grievous Will Run And Hide. For remainder of game, you may not deploy non-[Episode I] cards
         *              with ability. [Reflections II] objectives target Anakin instead of Luke. Your Destiny is
         *              suspended. Jedi gain [Pilot] skill. Your [Episode I] sites are immune to No Escape. At end of
         *              opponent’s turn, if you occupy more battlegrounds than opponent, opponent loses 1 Force. Flip
         *              this card if Grievous Will Run And Hide here unless Grievous alone at a battleground.
         * *
         * * 7 side — He’s A Coward
         * *
         * * While this side up, your Force drains are +1 where you have a clone with a Jedi or Padawan. X = number
         *              of battlegrounds your [Clone Army] cards occupy. If you just initiated a battle: peek at the
         *              top card of your Reserve Deck or Used Pile (may take it into hand or place it on bottom of
         *              Reserve Deck), then if X > 1, retrieve a [Clone Army] card into hand, then if X > 2, your
         *              clone may make a regular move (using landspeed for free) to the battle location. Flip this
         *              card if Grievous Will Run And Hide at a battleground or Grievous alone at a battleground.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("hunt").getOtherSideBlueprint();

        assertEquals("He's A Coward", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HuntForTheDroidGeneralDeploysItsStartingCards() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var center = scn.GetLSCard("center");
        var cylinders = scn.GetLSCard("cylinders");
        var run = scn.GetLSCard("run");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, chaleydonia, center);
        assertTrue(scn.IsRelatedTo(center, chaleydonia));
        assertInZone(Zone.SIDE_OF_TABLE, cylinders);
        assertTrue(scn.IsAttachedTo(chaleydonia, run));
        assertFalse(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralOnlyAllowsEpisodeOneCardsWithAbility() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var artoo = scn.GetLSCard("artoo");
        var trooper = scn.GetLSCard("trooper");
        var chaleydonia = scn.GetLSCard("chaleydonia");

        scn.StartGame();

        scn.MoveCardsToLSHand(luke, artoo, trooper);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        //test1: a non-[Episode I] card with ability may not deploy
        assertFalse(scn.LSDeployAvailable(luke));
        //test2: an [Episode I] card with ability may
        assertTrue(scn.LSDeployAvailable(trooper));
        //test3: a non-[Episode I] card without ability may
        assertTrue(scn.LSDeployAvailable(artoo));
    }

    @Test
    public void HuntForTheDroidGeneralDoesNotStopOpponentFromDeployingOtherCards() {
        var scn = GetScenario();

        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(vader));
    }

    protected VirtualTableScenario GetBringHimBeforeMeScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                }},
                25,
                25,
                HuntAloneStart,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HuntForTheDroidGeneralSuspendsYourDestiny() {
        var scn = GetBringHimBeforeMeScenario();

        var hunt = scn.GetLSCard("hunt");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var destiny = scn.GetDSCard("destiny");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(chaleydonia, vader);
        scn.SkipToLSTurn();
        assertEquals(0, scn.GetLSLostPileCount());
        //test1: no Force is lost to Your Destiny while the objective is on table
        scn.SkipToDSTurn(Phase.CONTROL);
        assertInZone(Zone.ATTACHED, destiny);
        assertEquals(0, scn.GetLSLostPileCount());
        //test2: Your Destiny works again once the objective is gone
        scn.MoveOutOfPlay(hunt);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(3, scn.GetLSLostPileCount());
    }

    protected VirtualTableScenario GetAgentsOfBlackSunScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("anakin", "200_2");
                    put("luke", "1_19");
                }},
                new HashMap<>()
                {{
                }},
                25,
                25,
                HuntAloneStart,
                AgentsStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HuntForTheDroidGeneralMakesReflectionsTwoObjectiveTargetAnakin() {
        var scn = GetAgentsOfBlackSunScenario();

        var anakin = scn.GetLSCard("anakin");
        var luke = scn.GetLSCard("luke");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var agents = scn.GetDSCard("agents");
        var xizor = scn.GetDSCard("xizor");

        scn.StartGame();

        //test1: Anakin at a battleground site keeps the objective from flipping
        scn.MoveCardsToLocation(chaleydonia, xizor, anakin);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(agents.isFlipped());
        //test2: Luke does not
        scn.MoveCardsToLSHand(anakin);
        scn.MoveCardsToLocation(chaleydonia, luke);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(agents.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralGivesJediPilotSkill() {
        var scn = GetScenario();

        var mace = scn.GetLSCard("mace");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSCard("chaleydonia"), mace, rebel);
        assertEquals(1, scn.GetIconCount(mace, Icon.PILOT));
        assertEquals(0, scn.GetIconCount(rebel, Icon.PILOT));
    }

    @Test
    public void HuntForTheDroidGeneralMakesOwnEpisodeOneSitesImmuneToNoEscape() {
        var scn = GetScenario();

        var center = scn.GetLSCard("center");
        var swamp = scn.GetLSCard("swamp");
        var nudj = scn.GetLSCard("nudj");
        var cylinders = scn.GetLSCard("cylinders");
        var escape = scn.GetDSCard("escape");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();

        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(center, nudj);
        scn.MoveCardsToDSHand(tusken);
        scn.MoveCardsToDSSideOfTable(escape);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(tusken);
        assertFalse(scn.DSHasCardChoiceAvailable(center));
    }

    @Test
    public void HuntForTheDroidGeneralLosesOpponentOneForceAtEndOfTheirTurnWhenOccupyingMoreBattlegrounds() {
        var scn = GetScenario();

        var chaleydonia = scn.GetLSCard("chaleydonia");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToLocation(chaleydonia, trooper);
        //test1: at end of opponent's turn opponent loses 1
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(1, scn.GetDSLostPileCount());
        //test2: not at the end of your own turn
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void HuntForTheDroidGeneralDoesNotLoseForceWhenBattlegroundsOccupiedAreEqual() {
        var scn = GetScenario();

        var chaleydonia = scn.GetLSCard("chaleydonia");
        var trooper = scn.GetLSCard("trooper");
        var tusken = scn.GetDSCard("tusken");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(chaleydonia, trooper);
        scn.MoveCardsToLocation(marketplace, tusken);
        scn.SkipToLSTurn();
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void HuntForTheDroidGeneralFlipsWhenYouForceDrainWhereTheEffectIs() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var trooper = scn.GetLSCard("trooper");
        var run = scn.GetLSCard("run");

        scn.StartGame();

        scn.MoveCardsToLocation(chaleydonia, trooper);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSForceDrainAt(chaleydonia);
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hunt, run));
        assertTrue(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralDoesNotFlipWhileGrievousAloneAtBattleground() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var grievous = scn.GetDSCard("grievous");
        var tusken = scn.GetDSCard("tusken");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(marketplace, grievous);
        //test1: Grievous alone at a battleground
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(hunt.isFlipped());
        //test2: Grievous no longer alone
        scn.MoveCardsToLocation(marketplace, tusken);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralFlipsWhileGrievousAloneAtNonBattleground() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var center = scn.GetLSCard("center");
        var grievous = scn.GetDSCard("grievous");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(center, grievous);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralBackFlipsWhenGrievousAloneAtBattleground() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var grievous = scn.GetDSCard("grievous");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(hunt.isFlipped());
        scn.MoveCardsToLocation(marketplace, grievous);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralBackFlipsWhenEffectReturnsToBattleground() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(hunt.isFlipped());
        scn.AttachCardsTo(marketplace, run);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralBackStaysUpWhenEffectLeavesTable() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(hunt.isFlipped());
        scn.MoveCardsToTopOfOwnLostPile(run);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(hunt.isFlipped());
    }

    @Test
    public void HuntForTheDroidGeneralBackAddsToForceDrainsWhereCloneIsWithJediOrPadawan() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var supply = scn.GetLSCard("supply");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var mace = scn.GetLSCard("mace");
        var anakin = scn.GetLSCard("anakin");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();

        scn.MoveLocationToTable(supply);
        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, anakin);
        scn.MoveCardsToLocation(supply, trooper2, rebel);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(hunt.isFlipped());
        //test1: a clone with a Padawan
        scn.LSForceDrainAt(chaleydonia);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
        scn.PassForceDrainStartResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        //test2: a clone without a Jedi or Padawan
        scn.LSForceDrainAt(supply);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void HuntForTheDroidGeneralBackAddsToForceDrainsWhereCloneIsWithJedi() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var trooper = scn.GetLSCard("trooper");
        var mace = scn.GetLSCard("mace");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, mace);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSForceDrainAt(chaleydonia);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void HuntForTheDroidGeneralBackPeeksRetrievesAndMovesCloneWithThreeBattlegroundsOccupied() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var center = scn.GetLSCard("center");
        var supply = scn.GetLSCard("supply");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var trooper4 = scn.GetLSCard("trooper4");
        var mace = scn.GetLSCard("mace");
        var swamp = scn.GetLSCard("swamp");
        var artoo = scn.GetLSCard("artoo");
        var cody = scn.GetLSCard("cody");
        var tusken = scn.GetDSCard("tusken");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(supply);
        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, mace, tusken);
        scn.MoveCardsToLocation(supply, trooper2);
        scn.MoveCardsToLocation(marketplace, trooper3);
        scn.MoveCardsToLocation(center, trooper4);
        scn.MoveCardsToTopOfOwnLostPile(artoo, cody);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(swamp);
        scn.LSInitiateBattle(chaleydonia);
        //test1: peek at the top card of Reserve Deck and take it into hand
        scn.LSChooseCard(swamp);
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSChoose("Take card into hand");
        scn.PassAllResponses();
        assertInHand(swamp);
        //test2: retrieve a [Clone Army] card into hand
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(cody);
        scn.PassAllResponses();
        assertInHand(cody);
        assertInZone(Zone.LOST_PILE, artoo);
        //test3: a clone may move to the battle for free
        int force = scn.GetLSForcePileCount();
        scn.LSChooseCard(trooper4);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper4));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void HuntForTheDroidGeneralBackPeeksAndRetrievesOnlyWithTwoBattlegroundsOccupied() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var supply = scn.GetLSCard("supply");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var mace = scn.GetLSCard("mace");
        var swamp = scn.GetLSCard("swamp");
        var artoo = scn.GetLSCard("artoo");
        var cody = scn.GetLSCard("cody");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();

        scn.MoveLocationToTable(supply);
        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, mace, tusken);
        scn.MoveCardsToLocation(supply, trooper2);
        scn.MoveCardsToTopOfOwnLostPile(artoo, cody);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(swamp);
        scn.LSInitiateBattle(chaleydonia);
        //test1: peek at the top card of Used Pile and place it on the bottom of Reserve Deck
        var top = scn.GetTopOfLSUsedPile();
        scn.LSChooseCard(top);
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSChoose("Place card on bottom of Reserve Deck");
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, top);
        assertEquals(top, scn.GetLSReserveDeck().getLast());
        //test2: retrieve a [Clone Army] card, but no clone moves
        scn.LSChooseCard(cody);
        scn.PassAllResponses();
        assertInHand(cody);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(supply, trooper2);
    }

    @Test
    public void HuntForTheDroidGeneralBackOnlyPeeksWithOneBattlegroundOccupied() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var supply = scn.GetLSCard("supply");
        var trooper = scn.GetLSCard("trooper");
        var mace = scn.GetLSCard("mace");
        var nudj = scn.GetLSCard("nudj");
        var swamp = scn.GetLSCard("swamp");
        var artoo = scn.GetLSCard("artoo");
        var cody = scn.GetLSCard("cody");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();

        scn.MoveLocationToTable(supply);
        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, mace, tusken);
        scn.MoveCardsToTopOfOwnLostPile(artoo, cody);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(swamp);
        scn.LSInitiateBattle(chaleydonia);
        scn.LSChooseCard(swamp);
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSChoose("Do not move the card");
        scn.PassAllResponses();
        assertEquals(swamp, scn.GetTopOfLSReserveDeck());
        assertInZone(Zone.LOST_PILE, cody);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void HuntForTheDroidGeneralBackDoesNotPeekWhenOpponentInitiatesBattle() {
        var scn = GetScenario();

        var hunt = scn.GetLSCard("hunt");
        var run = scn.GetLSCard("run");
        var chaleydonia = scn.GetLSCard("chaleydonia");
        var trooper = scn.GetLSCard("trooper");
        var mace = scn.GetLSCard("mace");
        var tusken = scn.GetDSCard("tusken");

        scn.StartGame();

        scn.AttachCardsTo(hunt, run);
        scn.MoveCardsToLocation(chaleydonia, trooper, mace, tusken);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(hunt.isFlipped());
        scn.DSInitiateBattle(chaleydonia);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
