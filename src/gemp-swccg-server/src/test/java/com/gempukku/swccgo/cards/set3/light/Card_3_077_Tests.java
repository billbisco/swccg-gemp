package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Ignore;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("mrbc", "3_077"); //Medium Repeating Blaster Cannon
                    put("nonwarrior","1_031"); //talz
                    put("cantina","1_128");
                    put("jp","7_131"); //tatooine: jabba's palace
                    put("kessel","1_126");
                    put("eg4","3_008"); //power droid (power source for artillery)
                    put("gunganGuard1","14_013"); //gungan guard (warrior with +2 move cost)
                    put("gunganGuard2","14_013");
                    put("mando1","216_030"); //heavy infantry mandolorian (warrior with landspeed = 3)
                    put("mando2","216_030");
                    put("yutani","8_001"); //captain yutani
                    put("destiny1","1_028"); //rebel trooper
                    put("destiny1b","1_028");
                    put("destiny2","202_007");
                    put("destiny2b","202_007");
                    put("sandcrawler","1_150"); //enclosed
                    put("landspeeder","1_151"); //open
                    put("generator","4_013"); //portable fusion generator
                    put("blaster","1_152");
                    put("guard","1_026"); //rebel guard (may not move)
                    put("generators","3_061"); //hoth: main power generators
                    put("trench","3_063"); //hoth: snow trench
                    put("generatorsV","210_015"); //hoth: main power generators (V)
                    put("yutaniCannon","200_004"); //captain yutani with blaster cannon
                    put("sabine","207_009"); //fires a blaster for free with +2
                    put("proficiency","5_035"); //blaster proficiency
                    put("clone","210_009"); //clone trooper: may redraw a weapon destiny
                    put("remote","3_028"); //artillery remote
                    put("display","7_080"); //weapons display
                    put("tactics","7_086"); //desperate tactics
                }},
                new HashMap<>()
                {{
                    put("barrier","1_249");
                    put("bubo","6_138"); //creature
                    put("eg6","1_175"); //opponent's power droid
                    put("disarmed","1_214");
                    put("barrage","3_140"); //walker barrage
                    put("atat","104_005"); //imperial walker
                    put("probe","3_090");
                    put("laser","3_161"); //probe droid laser
                    put("vader","1_168"); //immune to attrition < 5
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
    public void MRBCStatsAndKeywordsAreCorrect() {
        /**
         * Title: Medium Repeating Blaster Cannon
         * Uniqueness: Unrestricted
         * Side: Light
         * Type: Weapon
         * Subtype: Artillery
         * Destiny: 1
         * Icons: Hoth, Weapon
         * Game Text: Deploy on a site. May be moved by two warriors for 1 additional Force. Your warrior present
         *      may target up to two characters or two creatures at same or adjacent site using 2 Force.
         *      Draw two destiny. Target(s) hit if total destiny > total defense value.
         * Lore: Merr-Sonn Mark II repeating blaster. Accepts power cells from a very wide variety of sources,
         *      a benefit for Rebels accustomed to scavenging for supplies.
         * Set: Hoth
         * Rarity: C1
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("mrbc").getBlueprint();

        assertEquals("Medium Repeating Blaster Cannon", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.CANNON);
            add(Keyword.ARTILLERY_WEAPON_MAY_USE_DB_TRANSIT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.WEAPON);
        }});
        assertEquals(ExpansionSet.HOTH,card.getExpansionSet());
        assertEquals(Rarity.C1,card.getRarity());
    }

    @Test
    public void MRBCDeployCostTest() {
        //Test1: deploys on a site (yours, interior)
        //Test2: deploys on a site (opponent's, exterior)
        //Test3: does not deploy on a system
        //Test4: does not deploy on your warrior
        //Test5: deploys for 3 force
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var cantina = scn.GetLSCard("cantina");
        var kessel = scn.GetLSCard("kessel");
        var warrior = scn.GetLSFiller(1); //rebel trooper

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(kessel);

        scn.MoveCardsToLocation(marketplace, warrior);

        scn.MoveCardsToLSHand(mrbc);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.GetLSForcePileCount() >= 3); //enough to deploy
        assertTrue(scn.LSDeployAvailable(mrbc));
        scn.LSDeployCard(mrbc);

        assertTrue(scn.LSHasCardChoiceAvailable(cantina)); //Test1: deploys on a site (yours)
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace)); //Test2: deploys on a site (opponent's)
        assertFalse(scn.LSHasCardChoiceAvailable(kessel)); //Test3: does not deploy on non-site location
        assertFalse(scn.LSHasCardChoiceAvailable(warrior)); //Test4: does not deploy on your warrior
        assertEquals(0,scn.GetLSUsedPileCount());
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();

        assertEquals(3,scn.GetLSUsedPileCount()); //Test5: paid 3 to deploy
        assertTrue(scn.IsAttachedTo(cantina, mrbc));
        assertFalse(scn.CardsAtLocation(cantina, mrbc)); //(attached, so not 'at' for test)
    }

    /// ---------------- WEAPON FIRING TEST GROUP -----------------------

    @Test
    public void MRBCFireBasicActionTest() {
        //Test1: action provided to fire mrbc (during battle) when conditions are met:
        //      your warrior present, your power source present, opponent's character present
        //Test2: no action for firing at 2 targets is provided if only 1 eligible
        //Test3: when firing, must select a character to fire
        //Test4: must select 1 opponent's character as target
        //Test5: cost of 2 force is paid
        //Test6: 2 destiny are drawn
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var warrior = scn.GetLSFiller(1); //rebel trooper
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();

        scn.MoveLocationToTable(cantina);

        scn.MoveCardsToLocation(cantina, eg4, warrior, stormtrooper);

        scn.AttachCardsTo(cantina, mrbc);

        scn.SkipToLSTurn(Phase.BATTLE);

        assertEquals(5,scn.GetLSForcePileCount()); //enough to battle, fire
        scn.LSInitiateBattle(cantina);

        assertEquals(1,scn.GetLSUsedPileCount());

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(mrbc, "Fire")); //test1
        assertEquals(1,scn.LSGetActionChoices().size()); //test2
        assertFalse(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test2
        scn.LSUseCardAction(mrbc,"Fire");

        assertTrue(scn.LSDecisionAvailable("Choose character to fire")); //test3
        scn.LSChooseCard(warrior);

        assertTrue(scn.LSDecisionAvailable("Choose target")); //test4
        scn.LSChooseCard(stormtrooper);

        scn.DSPass(); //Use 2 Force - Optional responses
        scn.LSPass();

        assertEquals(3,scn.GetLSUsedPileCount()); //test5

        scn.DSPass(); //Fire Medium Repeating Blaster Cannon - Optional responses
        scn.LSPass();

        //first destiny
        scn.DSPass(); //COST_TO_DRAW_DESTINY_CARD - Optional responses
        scn.LSPass();

        scn.DSPass(); //ABOUT_TO_DRAW_DESTINY_CARD - Optional responses
        scn.LSPass();

        scn.DSPass(); //DESTINY_DRAWN - Optional responses
        scn.LSPass();

        scn.DSPass(); //COMPLETE_DESTINY_DRAW - Optional responses
        scn.LSPass();

        //second destiny
        scn.DSPass(); //COST_TO_DRAW_DESTINY_CARD - Optional responses
        scn.LSPass();

        scn.DSPass(); //ABOUT_TO_DRAW_DESTINY_CARD - Optional responses
        scn.LSPass();

        scn.DSPass(); //DESTINY_DRAWN - Optional responses
        scn.LSPass();

        scn.DSPass(); //COMPLETE_DESTINY_DRAW - Optional responses
        scn.LSPass();


        scn.DSPass(); //DRAWING_DESTINY_COMPLETE - Optional responses
        scn.LSPass();

        assertEquals(5,scn.GetLSUsedPileCount()); //drew 2 destiny
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); //finished weapon firing action
    }

    @Test
    public void MRBCMayTargetOneCharacterAtSameSite() {
        //Test1: warrior can fire mrbc with power source at one character, at same site, during battle
        //Test2: no option for firing at 2 targets if only 1 eligible
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var warrior = scn.GetLSFiller(1); //rebel trooper
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, eg4, warrior, stormtrooper);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(mrbc, "Fire")); //test1
        assertEquals(1,scn.LSGetActionChoices().size()); //test2
        assertFalse(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test2
        scn.LSUseCardAction(mrbc,"Fire");

        assertTrue(scn.LSDecisionAvailable("Choose character to fire"));
        scn.LSChooseCard(warrior);

        assertTrue(scn.LSDecisionAvailable("Choose target"));
        assertFalse(scn.LSDecisionAvailable("Choose targets"));
        scn.LSChooseCard(stormtrooper);
    }

    @Test
    public void MRBCMayTargetTwoCharacterAtSameSite() {
        //Test1: warrior can fire mrbc with power source at one character, at same site, during battle
        //Test2: warrior can fire mrbc with power source at two characters, at same site, during battle
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var warrior = scn.GetLSFiller(1); //rebel trooper
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper1 = scn.GetDSFiller(1);
        var stormtrooper2 = scn.GetDSFiller(2);

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, eg4, warrior, stormtrooper1, stormtrooper2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(2,scn.LSGetActionChoices().size()); //test1 (infer that choices are to fire at 1 or 2)
//        assertEquals("Fire Medium Repeating Blaster Cannon",scn.LSGetActionChoices().get(0));
//        assertEquals("Fire Medium Repeating Blaster Cannon at 2 targets",scn.LSGetActionChoices().get(1));
        assertTrue(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test2
        scn.LSUseCardAction(mrbc,"at 2 targets");

        assertTrue(scn.LSDecisionAvailable("Choose character to fire"));
        scn.LSChooseCard(warrior);

        assertTrue(scn.LSDecisionAvailable("Choose targets"));
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper1));
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper2));
        scn.LSChooseCards(stormtrooper1, stormtrooper2);
    }

    @Test
    public void MRBCMayNotFireWithoutPowerSourceTest() {
        //Test1: action not provided to fire mrbc (during battle) when no power source present
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior = scn.GetLSFiller(1); //rebel trooper
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, warrior, stormtrooper);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);

        assertEquals(5,scn.GetLSForcePileCount()); //enough to battle, fire
        scn.LSInitiateBattle(cantina);

        assertEquals(1,scn.GetLSUsedPileCount());

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(mrbc, "Fire")); //test1
    }

    @Test
    public void MRBCMayTargetOneCharacterAtAdjacentSite() {
        //Test1: warrior can fire mrbc with power source at one character, at adjacent site, during battle
        //Test2: no option for firing at 2 targets if only 1 eligible
        //Test3: only warrior with mrbc is eligible to fire
        //Test4: only opponent's character(s) in battle are eligible targets
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper1 = scn.GetDSFiller(1);
        var stormtrooper2 = scn.GetDSFiller(2);
        var stormtrooper3 = scn.GetDSFiller(3);
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, eg4, warrior1, stormtrooper2, stormtrooper3);
        scn.MoveCardsToLocation(marketplace, warrior2, stormtrooper1);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(mrbc, "Fire")); //test1
        assertEquals(1,scn.LSGetActionChoices().size()); //test2
        assertFalse(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test2
        scn.LSUseCardAction(mrbc,"Fire");

        assertTrue(scn.LSDecisionAvailable("Choose character to fire"));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior1)); //test3
        assertFalse(scn.LSHasCardChoiceAvailable(warrior2));
        scn.LSChooseCard(warrior1);

        assertTrue(scn.LSDecisionAvailable("Choose target"));
        assertFalse(scn.LSDecisionAvailable("Choose targets"));
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper1));
        assertFalse(scn.LSHasCardChoiceAvailable(stormtrooper2)); //test4
        assertFalse(scn.LSHasCardChoiceAvailable(stormtrooper3)); //test4
        scn.LSChooseCard(stormtrooper1);
    }

    @Test
    public void MRBCMayTargetTwoCharactersAtAdjacentSite() {
        //Test1: warrior can fire mrbc with power source at one character, at adjacent site, during battle
        //Test1: warrior can fire mrbc with power source at two characters, at adjacent site, during battle
        //Test3: only warrior with mrbc is eligible to fire
        //Test4: only opponent's characters in battle are eligible targets
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper1 = scn.GetDSFiller(1);
        var stormtrooper2 = scn.GetDSFiller(2);
        var stormtrooper3 = scn.GetDSFiller(3);
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, eg4, warrior1, stormtrooper3);
        scn.MoveCardsToLocation(marketplace, warrior2, stormtrooper1, stormtrooper2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(2,scn.LSGetActionChoices().size()); //test2
        assertTrue(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test2
        scn.LSUseCardAction(mrbc,"at 2 targets");

        assertTrue(scn.LSDecisionAvailable("Choose character to fire"));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior1)); //test3
        assertFalse(scn.LSHasCardChoiceAvailable(warrior2));
        scn.LSChooseCard(warrior1);

        assertTrue(scn.LSDecisionAvailable("Choose targets"));
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper1));
        assertTrue(scn.LSHasCardChoiceAvailable(stormtrooper2));
        assertFalse(scn.LSHasCardChoiceAvailable(stormtrooper3)); //test4
        scn.LSChooseCards(stormtrooper1, stormtrooper2);
    }

    @Test
    public void MRBCMayNotFireWithoutWarriorTest() {
        //Test1: action not provided to fire mrbc (during battle) when no warrior present
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var nonwarrior = scn.GetLSCard("nonwarrior");
        var cantina = scn.GetLSCard("cantina");

        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, eg4, nonwarrior, stormtrooper);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(mrbc, "Fire")); //test1
    }

    /// fire tests to add:
    //cannot fire at non-adjacent sites (battle at related, but non-adjacent site?)
    // firing outside of battle (via sorry about the mess?), can target 1 character at same site and 1 at adjacent site
    //can fire at creatures
    //check destiny draws (0, 1, or 2)
    //check hit vs defense for 1 character
    //check hit vs combined defense for 2 characters
    //verify hit targets are lost after battle
    //verify cannot target vehicles/starships


    /// ---------------- MOVEMENT TEST GROUP -----------------------

    @Test
    public void MRBCMayNotSelfMoveTest() {
        //Test1: no movement phase actions available when alone
        //      no self-move with landspeed (even with power source present)
        //      no MRBC-specific carry action
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var eg4 = scn.GetLSCard("eg4");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace
        scn.MoveCardsToLocation(cantina, eg4);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertTrue(scn.LSMoveAvailable(eg4)); //landspeed to marketplace (DS starting site)
        assertFalse(scn.LSCardActionAvailable(mrbc)); //no actions of any kind
    }

    @Test
    public void MRBCCanBeCarriedBasicTest() {
        //Test1: MRBC present with 2 warriors can be carried to an adjacent site
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1, warrior2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(5,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        assertTrue(scn.LSMoveAvailable(warrior1)); //landspeed to marketplace
        assertTrue(scn.LSMoveAvailable(warrior2)); //landspeed to marketplace
        assertTrue(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
        scn.LSUseCardAction(mrbc,"Move using two warriors");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertFalse(scn.LSHasCardChoiceAvailable(cantina));
        scn.LSChooseCard(marketplace);

        assertTrue(scn.LSDecisionAvailable("Choose first warrior"));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior1));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior2));
        scn.LSChooseCard(warrior1);

        assertTrue(scn.LSDecisionAvailable("Choose second warrior"));
        assertFalse(scn.LSHasCardChoiceAvailable(warrior1));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior2));
        scn.LSChooseCard(warrior2);

        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertEquals(2,scn.GetLSForcePileCount()); //paid 3 to move
        assertTrue(scn.CardsAtLocation(marketplace, warrior1));
        assertTrue(scn.CardsAtLocation(marketplace, warrior2));
        assertFalse(scn.IsAttachedTo(cantina,mrbc));
        assertTrue(scn.IsAttachedTo(marketplace,mrbc));
    }

    @Test
    public void MRBCCannotBeCarriedIfLessThanTwoWarriorsTest() {
        //Test1: MRBC present with 1 warrior cannot be carried to an adjacent site
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertTrue(scn.GetLSForcePileCount() >= 3); //enough to pay cost to move

        assertTrue(scn.LSMoveAvailable(warrior1)); //landspeed to marketplace
        assertFalse(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
    }

    @Test
    public void MRBCCannotBeCarriedIfWarriorCannotMoveTest() {
        //Test1: MRBC present with 2 warriors (but only 1 can move) cannot be carried to an adjacent site

        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var cantina = scn.GetLSCard("cantina");

        var barrier = scn.GetDSCard("barrier");

        scn.MoveCardsToLSHand(warrior2);
        scn.MoveCardsToDSHand(barrier);

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1);
        scn.AttachCardsTo(cantina, mrbc);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(warrior2);
        scn.LSChooseCard(cantina);
        scn.DSPass();
        scn.LSPass();
        scn.DSPlayCard(barrier);
        scn.PassAllResponses();

        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.GetLSForcePileCount() >= 3); //enough to pay cost to move

        assertTrue(scn.LSMoveAvailable(warrior1)); //landspeed to marketplace
        assertFalse(scn.LSMoveAvailable(warrior2)); //landspeed to marketplace
        assertFalse(scn.LSCardActionAvailable(mrbc, "Move using two warriors")); //test1
    }

    @Test
    public void MRBCCannotBeCarriedIfCannotPayCostTest() {
        //Test1: MRBC present with 2 warriors cannot be carried if not enough in Force Pile to pay for the movement
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var gunganGuard1 = scn.GetLSCard("gunganGuard1"); //move cost = 3
        var gunganGuard2 = scn.GetLSCard("gunganGuard2");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, gunganGuard1, gunganGuard2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        scn.LSActivateForceCheat(1);
        assertEquals(6,scn.GetLSForcePileCount()); //just less than the cost 7 to move (3 + 3 + 1)

        assertTrue(scn.LSMoveAvailable(gunganGuard1)); //landspeed to marketplace
        assertTrue(scn.LSMoveAvailable(gunganGuard2)); //landspeed to marketplace
        assertFalse(scn.LSCardActionAvailable(mrbc, "Move using two warriors")); //test1
    }

    @Test
    public void MRBCWarriorThatAlreadyMovedCannotCarryTest() {
        //Test1: MRBC present with 2 warriors (but 1 has already used regular move action) cannot be carried to an adjacent site

        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1);
        scn.MoveCardsToLocation(marketplace,warrior2);
        scn.AttachCardsTo(cantina, mrbc);

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(warrior2,"Move");
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();
        scn.DSPass();

        assertTrue(scn.GetLSForcePileCount() >= 3); //enough to pay cost to move

        assertTrue(scn.LSMoveAvailable(warrior1)); //landspeed to marketplace
        assertFalse(scn.LSMoveAvailable(warrior2)); //already moved
        assertFalse(scn.LSCardActionAvailable(mrbc, "Move using two warriors")); //test1
    }

    @Test
    public void MRBCWarriorThatCarriedCannotMoveAgainTest() {
        //carried MRBC uses the target warrior's regular move action for the turn
        //Test1: warriors that carried mrbc cannot perform another landspeed move to adjacent site
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var warrior3 = scn.GetLSFiller(3);
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1, warrior2);
        scn.MoveCardsToLocation(marketplace,warrior3);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertTrue(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
        scn.LSUseCardAction(mrbc,"Move using two warriors");
        scn.LSChooseCard(marketplace);
        scn.LSChooseCard(warrior1);
        scn.LSChooseCard(warrior2);
        scn.PassAllResponses();
        scn.DSPass();

        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertEquals(2,scn.GetLSForcePileCount()); //enough to pay for regular movement
        assertTrue(scn.CardsAtLocation(marketplace, warrior1, warrior2, warrior3));
        assertFalse(scn.LSMoveAvailable(warrior1)); //test1
        assertFalse(scn.LSMoveAvailable(warrior2)); //test1
        assertTrue(scn.LSMoveAvailable(warrior3));
    }

    @Test
    public void MRBCCarryActionIsUnlimitedTest() {
        //MRBC can be carried multiple times per turn (but will need different warrior pairs each time)
        //Test1: action is available to move MRBC a second time in the same turn
        //Test2: MRBC is successfully moved a second time
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var warrior2 = scn.GetLSFiller(2);
        var warrior3 = scn.GetLSFiller(3);
        var warrior4 = scn.GetLSFiller(4);
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, warrior1, warrior2);
        scn.MoveCardsToLocation(marketplace,warrior3, warrior4);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        scn.LSActivateForceCheat(1);

        scn.LSUseCardAction(mrbc,"Move using two warriors");
        scn.LSChooseCard(marketplace);
        scn.LSChooseCard(warrior1);
        scn.LSChooseCard(warrior2);
        scn.PassAllResponses();
        scn.DSPass();

        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertEquals(3,scn.GetLSForcePileCount()); //enough to pay for regular movement
        assertTrue(scn.CardsAtLocation(marketplace, warrior1, warrior2, warrior3, warrior4));
        assertTrue(scn.IsAttachedTo(marketplace,mrbc));

        scn.LSUseCardAction(mrbc,"Move using two warriors");
        scn.LSChooseCard(cantina);
        scn.LSChooseCard(warrior3);
        scn.LSChooseCard(warrior4);
        scn.PassAllResponses();
        scn.DSPass();

        assertTrue(scn.CardsAtLocation(cantina, warrior3, warrior4));
        assertTrue(scn.IsAttachedTo(cantina,mrbc));
    }

    @Test
    public void MRBCCarryIsLimitedToLowestWarriorLandspeedTest() {
        //Test1: MRBC present with 2 warriors can be carried only to sites within range of the lowest landspeed
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var mando1 = scn.GetLSCard("mando1");
        var cantina = scn.GetLSCard("cantina");
        var jp = scn.GetLSCard("jp");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveLocationToTable(jp); //now site order is jp - marketplace - cantina
        scn.MoveCardsToLocation(cantina, warrior1, mando1);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(7,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        assertTrue(scn.LSMoveAvailable(warrior1)); //landspeed to marketplace
        assertTrue(scn.LSMoveAvailable(mando1)); //landspeed to marketplace or jp
        assertTrue(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
        scn.LSUseCardAction(mrbc,"Move using two warriors");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertFalse(scn.LSHasCardChoiceAvailable(jp)); //test1
    }

    @Test
    public void MRBCCanBeCarriedToNonAdjacentSitesTest() {
        //Test1: MRBC present with 2 warriors with landspeed > 1 can be targeted to carry to a non-adjacent site in range
        //Test2: carry action completes
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var mando1 = scn.GetLSCard("mando1");
        var mando2 = scn.GetLSCard("mando2");
        var cantina = scn.GetLSCard("cantina");
        var jp = scn.GetLSCard("jp");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveLocationToTable(jp); //now site order is jp - marketplace - cantina
        scn.MoveCardsToLocation(cantina, mando1, mando2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(7,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        scn.LSUseCardAction(mrbc,"Move using two warriors");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertTrue(scn.LSHasCardChoiceAvailable(jp)); //test1
        scn.LSChooseCard(jp);

        assertTrue(scn.LSDecisionAvailable("Choose first warrior"));
        scn.LSChooseCard(mando1);

        assertTrue(scn.LSDecisionAvailable("Choose second warrior"));
        scn.LSChooseCard(mando2);

        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertTrue(scn.CardsAtLocation(jp, mando1, mando2));
        assertTrue(scn.IsAttachedTo(jp,mrbc)); //test2
    }

    @Test
    public void MRBCWarriorCarrySelectionIsLimitedByLandspeedTest() {
        //Test1: warrior with insufficient landspeed to reach the target site cannot be selected as first warrior
        //Test2: warrior with insufficient landspeed to reach the target site cannot be selected as second warrior
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior1 = scn.GetLSFiller(1);
        var mando1 = scn.GetLSCard("mando1");
        var mando2 = scn.GetLSCard("mando2");
        var cantina = scn.GetLSCard("cantina");
        var jp = scn.GetLSCard("jp");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveLocationToTable(jp); //now site order is jp - marketplace - cantina
        scn.MoveCardsToLocation(cantina, warrior1, mando1, mando2);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(7,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        scn.LSUseCardAction(mrbc,"Move using two warriors");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertTrue(scn.LSHasCardChoiceAvailable(jp)); //test1
        scn.LSChooseCard(jp);

        assertTrue(scn.LSDecisionAvailable("Choose first warrior"));
        assertTrue(scn.LSHasCardChoiceAvailable(mando1));
        assertTrue(scn.LSHasCardChoiceAvailable(mando2));
        assertFalse(scn.LSHasCardChoiceAvailable(warrior1)); //test2
        scn.LSChooseCard(mando1);

        assertTrue(scn.LSDecisionAvailable("Choose second warrior"));
        assertFalse(scn.LSHasCardChoiceAvailable(mando1));
        assertTrue(scn.LSHasCardChoiceAvailable(mando2));
        assertFalse(scn.LSHasCardChoiceAvailable(warrior1)); //test3
    }

    @Test
    public void MRBCCanBeCarriedByYutaniBasicTest() {
        //Test1: MRBC present with Yutani can be carried to an adjacent site by Yutani alone
        //Test2: paid force cost of 1
        //Test3: Yutani and MRBC successfully moved
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var yutani = scn.GetLSCard("yutani");
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, yutani);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(5,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        assertTrue(scn.LSMoveAvailable(yutani)); //landspeed to marketplace
        assertFalse(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
        assertTrue(scn.LSCardActionAvailable(mrbc, "Move (for free) using one warrior")); //test1
        scn.LSUseCardAction(mrbc,"Move (for free) using one warrior");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertFalse(scn.LSHasCardChoiceAvailable(cantina));
        scn.LSChooseCard(marketplace);

        assertTrue(scn.LSDecisionAvailable("Choose warrior"));
        assertTrue(scn.LSHasCardChoiceAvailable(yutani));
        scn.LSChooseCard(yutani);

        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertEquals(4,scn.GetLSForcePileCount()); //test2
        assertTrue(scn.CardsAtLocation(marketplace, yutani));
        assertFalse(scn.IsAttachedTo(cantina,mrbc));
        assertTrue(scn.IsAttachedTo(marketplace,mrbc)); //test3
    }

    @Test
    public void MRBCCanBeCarriedByWarriorAndYutaniTest() {
        //Test1: MRBC present with Yutani can be carried to an adjacent site by Yutani and another warrior for +1 cost
        //Test2: paid force cost of 3
        //Test3: Yutani, warrior, and MRBC successfully moved
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var warrior = scn.GetLSFiller(1);
        var yutani = scn.GetLSCard("yutani");
        var cantina = scn.GetLSCard("cantina");

        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina); //adjacent to marketplace (DS starting site)
        scn.MoveCardsToLocation(cantina, yutani, warrior);
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);

        assertEquals(5,scn.GetLSForcePileCount()); //enough to pay cost 3 to move

        assertTrue(scn.LSMoveAvailable(yutani)); //landspeed to marketplace
        assertTrue(scn.LSMoveAvailable(warrior)); //landspeed to marketplace
        assertTrue(scn.LSCardActionAvailable(mrbc, "Move using two warriors"));
        assertTrue(scn.LSCardActionAvailable(mrbc, "Move (for free) using one warrior")); //test1
        scn.LSUseCardAction(mrbc,"Move using two warriors");

        assertTrue(scn.LSDecisionAvailable("Choose site"));
        assertTrue(scn.LSHasCardChoiceAvailable(marketplace));
        assertFalse(scn.LSHasCardChoiceAvailable(cantina));
        scn.LSChooseCard(marketplace);

        assertTrue(scn.LSDecisionAvailable("Choose first warrior"));
        assertTrue(scn.LSHasCardChoiceAvailable(yutani));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior));
        scn.LSChooseCard(yutani);

        assertTrue(scn.LSDecisionAvailable("Choose second warrior"));
        assertFalse(scn.LSHasCardChoiceAvailable(yutani));
        assertTrue(scn.LSHasCardChoiceAvailable(warrior));
        scn.LSChooseCard(warrior);

        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertEquals(2,scn.GetLSForcePileCount()); //paid 3 to move
        assertTrue(scn.CardsAtLocation(marketplace, yutani));
        assertTrue(scn.CardsAtLocation(marketplace, warrior));
        assertFalse(scn.IsAttachedTo(cantina,mrbc));
        assertTrue(scn.IsAttachedTo(marketplace,mrbc));
    }

    /// other move tests to add
    //could be clearer to use hoth marker sites for clear landspeed move checks?

    //can use DB transit
    //can only use DB transit once per turn
    //can fire, carry, etc after DB transit (checks properly re-attached to destination)

    //can only choose warriors
    //can only choose warriors within movement cost limitations for site selected
    //cannot choose undercover spy

    //warrior aboard open vehicle

    //'just moved' tests:
    //  racing swoop can follow either of 2 warriors that carried MRBC
    //  grand admiral thrawn (V)

    private VirtualTableScenario cannonAtCantinaWith(String... lightCards) {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSFiller(1), scn.GetDSFiller(1), scn.GetDSFiller(2));
        for (String name : lightCards) {
            scn.MoveCardsToLocation(cantina, scn.GetLSCard(name));
        }
        scn.AttachCardsTo(cantina, scn.GetLSCard("mrbc"));
        return scn;
    }

    private void initiateBattle(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("cantina"));
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private void fireAtBothStormtroopers(VirtualTableScenario scn, String destiny1, String destiny2) {
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(destiny1), scn.GetLSCard(destiny2));
        scn.LSUseCardAction(scn.GetLSCard("mrbc"), "at 2 targets");
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.LSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
        scn.PassAllResponses();
    }

    private void chooseHitOrder(VirtualTableScenario scn) {
        scn.LSExpectDecision("Choose effect to be performed first");
        scn.LSDecided(0);
        scn.PassAllResponses();
    }

    @Test
    public void MRBCHitsBothTargetsWhenTotalDestinyIsMoreThanTotalDefenseValue() {
        var scn = cannonAtCantinaWith("eg4");
        initiateBattle(scn);
        int force = scn.GetLSForcePileCount();

        fireAtBothStormtroopers(scn, "destiny1", "destiny2"); //1 + 2 > 1 + 1
        chooseHitOrder(scn);

        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void MRBCMissesBothTargetsWhenTotalDestinyEqualsTotalDefenseValue() {
        var scn = cannonAtCantinaWith("eg4");
        initiateBattle(scn);

        fireAtBothStormtroopers(scn, "destiny1", "destiny1b"); //1 + 1 = 1 + 1

        assertFalse(scn.GetDSFiller(1).isHit());
        assertFalse(scn.GetDSFiller(2).isHit());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void MRBCHitsACreature() {
        //test1: only one creature takes part in an attack, so no option for two targets
        //test2: total destiny (2 + 1) + (2 + 1) hits defense value 5, which 2 + 2 would not
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var bubo = scn.GetDSCard("bubo");
        var mrbc = scn.GetLSCard("mrbc");
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.AttachCardsTo(trooper, scn.GetLSCard("generator"));
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(cantina, bubo);
        scn.PassDeployActions();
        scn.PassAllResponses();
        scn.LSUseCardAction(cantina, "Initiate attack on creature");
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(mrbc, "at 2 targets")); //test1
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny2"), scn.GetLSCard("destiny2b"));
        scn.LSUseCardAction(mrbc, "Fire");
        scn.LSChooseCard(trooper);
        scn.LSChooseCard(bubo);
        scn.PassAllResponses();
        assertEquals(5, scn.GetDefense(bubo));
        assertTrue(bubo.isHit()); //test2
    }

    @Test
    public void MRBCPowerDroidMustBePresentAndYours() {
        //test1: opponent's power droid does not count
        var scn = cannonAtCantinaWith();
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("eg6"));
        initiateBattle(scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Fire")); //test1
    }

    @Test
    public void MRBCNotPoweredByPowerDroidAboardEnclosedVehicle() {
        var scn = cannonAtCantinaWith("sandcrawler");
        scn.BoardAsPassenger(scn.GetLSCard("sandcrawler"), scn.GetLSCard("eg4"));
        initiateBattle(scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Fire"));
    }

    @Test
    public void MRBCPoweredByPortableFusionGenerator() {
        var scn = cannonAtCantinaWith();
        scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetLSCard("generator"));
        initiateBattle(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Fire"));

        fireAtBothStormtroopers(scn, "destiny1", "destiny1b"); //(1 + 1) + (1 + 1) > 2 with the generator
        chooseHitOrder(scn);
        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
    }

    @Test
    public void MRBCCountsAsTheWeaponItsWarriorFiresThisBattle() {
        var scn = cannonAtCantinaWith("eg4");
        var blaster = scn.GetLSCard("blaster");
        scn.AttachCardsTo(scn.GetLSFiller(1), blaster);
        scn.EnsureLSForcePile(8);
        initiateBattle(scn);
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));

        fireAtBothStormtroopers(scn, "destiny1", "destiny1b");
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(blaster, "Fire"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Fire"));
    }

    @Test
    public void MRBCCannotBeCarriedByWarriorWhoMayNotCarryWeapons() {
        var scn = cannonAtCantinaWith();
        var second = scn.GetLSFiller(2);
        var disarmed = scn.GetDSCard("disarmed");
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), second);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.GetLSForcePileCount() >= 3);
        scn.AttachCardsTo(second, disarmed);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(second));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Move using two warriors"));
    }

    @Test
    public void MRBCCannotBeCarriedByRebelGuard() {
        var scn = cannonAtCantinaWith("guard");
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSFiller(1)));
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("guard")));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Move using two warriors"));
    }

    @Test
    public void MRBCCannotBeCarriedByWarriorAboardVehicle() {
        var scn = cannonAtCantinaWith("landspeeder");
        var second = scn.GetLSFiller(2);
        scn.BoardAsPassenger(scn.GetLSCard("landspeeder"), second);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Move using two warriors"));
    }

    @Test
    public void MRBCFollowsHothSitesText() {
        //test1: the forfeit value printed in its box is 1
        //test2: powered at Main Power Generators without a power droid
        var scn = GetScenario();
        var generators = scn.GetLSCard("generators");
        var mrbc = scn.GetLSCard("mrbc");

        scn.StartGame();
        scn.MoveLocationToTable(generators);
        scn.MoveCardsToLocation(generators, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.AttachCardsTo(generators, mrbc);
        assertEquals(1, scn.GetForfeit(mrbc)); //test1

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(generators);
        scn.PassBattleStartResponses();
        assertTrue(scn.LSCardActionAvailable(mrbc, "Fire")); //test2
    }

    @Test
    public void MRBCMayBeLostToWalkerBarrage() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var mrbc = scn.GetLSCard("mrbc");
        var barrage = scn.GetDSCard("barrage");
        var atat = scn.GetDSCard("atat");

        scn.StartGame();
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, atat);
        scn.AttachCardsTo(trench, mrbc);
        scn.MoveCardsToHand(barrage);

        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1); //1 + 1 > 1
        scn.DSPlayCard(barrage);
        scn.DSChooseCard(atat);
        scn.DSChooseCard(mrbc);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, mrbc.getZone());
    }

    /** The two fillers at the cantina begin to carry the cannon to the marketplace; all costs are paid. */
    private void beginCarryingToMarketplace(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("mrbc"), "Move using two warriors");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.LSChooseCard(scn.GetLSFiller(2));
        scn.PassResponses(" Force - Optional responses");
        scn.PassResponses(" Force - Optional responses");
        scn.PassResponses(" Force - Optional responses");
    }

    private VirtualTableScenario readyToCarryToMarketplace(VirtualTableScenario scn) {
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.AttachCardsTo(cantina, scn.GetLSCard("mrbc"));
        return scn;
    }

    @Test
    public void MRBCAndBothWarriorsMoveSimultaneously() {
        var scn = readyToCarryToMarketplace(GetScenario());
        var cantina = scn.GetLSCard("cantina");
        var marketplace = scn.GetDSStartingLocation();
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        beginCarryingToMarketplace(scn);

        //both warriors are moving, neither has moved
        scn.DSExpectDecision("Optional responses");
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.CardsAtLocation(cantina, scn.GetLSFiller(1), scn.GetLSFiller(2)));
        assertTrue(scn.IsAttachedTo(cantina, scn.GetLSCard("mrbc")));

        //the first response after the move finds all three cards at the new site
        scn.PassResponses("Optional responses");
        scn.DSExpectDecision("Optional responses");
        assertTrue(scn.CardsAtLocation(marketplace, scn.GetLSFiller(1), scn.GetLSFiller(2)));
        assertTrue(scn.IsAttachedTo(marketplace, scn.GetLSCard("mrbc")));
        scn.PassResponses("Optional responses");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void MRBCResponseToTheMoveSeesBothWarriorsAtOnce() {
        var scn = readyToCarryToMarketplace(new VirtualTableScenario(
                new HashMap<>() {{
                    put("mrbc", "3_077");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("freeze", "8_143"); //response to a Rebel that just moved
                    put("trooper", "1_194"); //stormtrooper
                    put("rifle", "1_312"); //blaster rifle
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        ));
        var marketplace = scn.GetDSStartingLocation();
        var freeze = scn.GetDSCard("freeze");
        scn.MoveCardsToDSHand(freeze);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.SkipToLSTurn(Phase.MOVE);
        beginCarryingToMarketplace(scn);
        scn.PassResponses("Optional responses");

        //Freeze! responds to one Rebel that just moved: it is offered for each of the two warriors in the same response
        var freezeId = String.valueOf(freeze.getCardId());
        assertEquals(List.of(freezeId, freezeId), scn.DSGetCardChoices());
        scn.DSDecided("0");
        scn.DSExpectDecision("Choose Rebel");
        scn.DSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertTrue(scn.CardsAtLocation(marketplace, scn.GetLSFiller(1), scn.GetLSFiller(2)));
        assertTrue(scn.IsAttachedTo(marketplace, scn.GetLSCard("mrbc")));
    }

    @Test
    public void MRBCPassesThroughSitesTogetherWithItsWarriors() {
        var scn = GetScenario();
        var mrbc = scn.GetLSCard("mrbc");
        var cantina = scn.GetLSCard("cantina");
        var jp = scn.GetLSCard("jp");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(jp); //site order is jp - marketplace - cantina
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("mando1"), scn.GetLSCard("mando2"));
        scn.AttachCardsTo(cantina, mrbc);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(mrbc, "Move using two warriors");
        scn.LSChooseCard(jp);
        scn.LSChooseCard(scn.GetLSCard("mando1"));
        scn.LSChooseCard(scn.GetLSCard("mando2"));
        scn.PassResponses(" Force - Optional responses");
        scn.PassResponses(" Force - Optional responses");
        scn.PassResponses(" Force - Optional responses");
        scn.PassResponses("Optional responses");
        scn.DSExpectDecision("Optional responses");
        assertTrue(scn.CardsAtLocation(marketplace, scn.GetLSCard("mando1"), scn.GetLSCard("mando2")));
        assertTrue(scn.IsAttachedTo(marketplace, mrbc));
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(jp, scn.GetLSCard("mando1"), scn.GetLSCard("mando2")));
        assertTrue(scn.IsAttachedTo(jp, mrbc));
    }

    @Test
    public void MRBCStaysWhereACarrierIsLostDuringTheMove() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("mrbc", "3_077");
                    put("cantina", "1_128");
                    put("jp", "7_131");
                    put("mando1", "216_030"); //landspeed = 3
                    put("mando2", "216_030");
                }},
                new HashMap<>() {{
                    put("mine", "3_160"); //'explodes' if a character moves across its site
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
        var mrbc = scn.GetLSCard("mrbc");
        var mando1 = scn.GetLSCard("mando1");
        var mando2 = scn.GetLSCard("mando2");
        var mine = scn.GetDSCard("mine");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("jp")); //site order is jp - marketplace - cantina
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), mando1, mando2);
        scn.AttachCardsTo(scn.GetLSCard("cantina"), mrbc);
        scn.AttachCardsTo(marketplace, mine);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareDSDestiny(7);
        scn.LSUseCardAction(mrbc, "Move using two warriors");
        scn.LSChooseCard(scn.GetLSCard("jp"));
        scn.LSChooseCard(mando1);
        scn.LSChooseCard(mando2);
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, com.gempukku.swccgo.logic.GameUtils.getZoneFromZoneTop(mando1.getZone()));
        assertTrue(scn.CardsAtLocation(marketplace, mando2));
        assertTrue(scn.IsAttachedTo(marketplace, mrbc));
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void MRBCDestinyDrawsAreEachPlusOneAtSnowTrench() {
        var scn = GetScenario();

        var trench = scn.GetLSCard("trench");
        var mrbc = scn.GetLSCard("mrbc");

        scn.StartGame();
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, scn.GetLSFiller(1), scn.GetLSCard("eg4"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.AttachCardsTo(trench, mrbc);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(trench);
        scn.PassBattleStartResponses();
        fireAtBothStormtroopers(scn, "destiny1", "destiny1b"); //(1 + 1) + (1 + 1) > 2
        chooseHitOrder(scn);
        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
    }

    @Test
    public void MRBCPoweredAtOtherHothSitesByVirtualMainPowerGenerators() {
        //test1: no power source at Snow Trench
        //test2: Main Power Generators (V) on table powers it there
        for (boolean generators : new boolean[]{false, true}) {
            var scn = GetScenario();
            var trench = scn.GetLSCard("trench");
            var mrbc = scn.GetLSCard("mrbc");

            scn.StartGame();
            scn.MoveLocationToTable(trench);
            if (generators) {
                scn.MoveLocationToTable(scn.GetLSCard("generatorsV"));
            }
            scn.MoveCardsToLocation(trench, scn.GetLSFiller(1), scn.GetDSFiller(1));
            scn.AttachCardsTo(trench, mrbc);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(trench);
            scn.PassBattleStartResponses();
            assertEquals(generators, scn.LSCardActionAvailable(mrbc, "Fire"));
        }
    }

    @Test
    public void MRBCPoweredByCaptainYutaniWithBlasterCannon() {
        var scn = cannonAtCantinaWith("yutaniCannon");
        initiateBattle(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("mrbc"), "Fire"));
    }

    @Test
    public void MRBCFiredBySabineWrenIsFreeAndAddsTwo() {
        var scn = cannonAtCantinaWith("eg4", "sabine");
        initiateBattle(scn);
        int force = scn.GetLSForcePileCount();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny1"), scn.GetLSCard("destiny1b"));
        scn.LSUseCardAction(scn.GetLSCard("mrbc"), "at 2 targets");
        scn.LSChooseYes(); //for free and add 2
        scn.LSChooseCard(scn.GetLSCard("sabine"));
        scn.LSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
        scn.PassAllResponses();
        chooseHitOrder(scn); //1 + 1 + 2 > 2
        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void MRBCIsABlasterForBlasterProficiency() {
        //total destiny 1 + 1 + 3 > 2, without Blaster Proficiency it would miss
        var scn = cannonAtCantinaWith("eg4");
        var proficiency = scn.GetLSCard("proficiency");
        scn.MoveCardsToHand(proficiency);
        initiateBattle(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny1"), scn.GetLSCard("destiny1b"));
        scn.LSUseCardAction(scn.GetLSCard("mrbc"), "at 2 targets");
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.LSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassResponses("Use 2 Force");
        scn.DSPass();
        scn.LSPlayCard(proficiency);
        scn.PassAllResponses();
        scn.PassAllResponses();
        chooseHitOrder(scn);
        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
    }

    @Test
    public void MRBCDestinyMayBeRedrawnByCloneTrooper() {
        var scn = cannonAtCantinaWith("eg4", "clone");
        initiateBattle(scn);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny2"), scn.GetLSCard("destiny1"), scn.GetLSCard("destiny1b"));
        scn.LSUseCardAction(scn.GetLSCard("mrbc"), "at 2 targets");
        scn.LSChooseCard(scn.GetLSCard("clone"));
        scn.LSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassResponses("Use 2 Force");
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("clone"), "re-draw");
        scn.PassAllResponses();
        scn.PassAllResponses();
        chooseHitOrder(scn); //1 replaced by 1, then 2: 1 + 2 > 2
        assertTrue(scn.GetDSFiller(1).isHit());
        assertTrue(scn.GetDSFiller(2).isHit());
    }

    @Test
    public void MRBCMayBeFiredFromAnotherSiteByArtilleryRemote() {
        //the warrior with the remote is at another Tatooine site
        var scn = GetScenario();

        var cantina = scn.GetLSCard("cantina");
        var jp = scn.GetLSCard("jp");
        var mrbc = scn.GetLSCard("mrbc");
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(jp);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("eg4"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.AttachCardsTo(cantina, mrbc);
        scn.MoveCardsToLocation(jp, trooper);
        scn.AttachCardsTo(trooper, scn.GetLSCard("remote"));
        scn.EnsureLSForcePile(4);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny1"), scn.GetLSCard("destiny2"));
        scn.LSUseCardAction(scn.GetLSCard("remote"));
        scn.LSChooseCard(mrbc);
        scn.LSChooseOption("2 targets");
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.PassAllResponses();
        chooseHitOrder(scn); //1 + 2 > 2, hit outside a battle: lost
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void MRBCMayBeTargetedByProbeDroidLaser() {
        //test1: destiny 5 is not more than 5
        //test2: destiny 6 is
        for (int destiny = 5; destiny <= 6; ++destiny) {
            var scn = cannonAtCantinaWith();
            var mrbc = scn.GetLSCard("mrbc");
            var laser = scn.GetDSCard("laser");
            var probe = scn.GetDSCard("probe");
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), probe);
            scn.AttachCardsTo(probe, laser);

            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSCard("cantina"));
            scn.PassBattleStartResponses();
            scn.PrepareDSDestiny(destiny);
            scn.DSUseCardAction(laser, "Fire");
            scn.DSChooseCard(mrbc);
            scn.PassAllResponses();
            assertEquals(destiny == 6, mrbc.getZone() == Zone.TOP_OF_LOST_PILE);
        }
    }

    @Test
    public void MRBCMayBeDeployedFromLostPileByWeaponsDisplay() {
        var scn = GetScenario();

        var mrbc = scn.GetLSCard("mrbc");
        var display = scn.GetLSCard("display");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(display);
        scn.MoveCardsToTopOfLSLostPile(mrbc);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(display);
        scn.PassAllResponses();
        scn.LSChooseCard(mrbc);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), mrbc));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void MRBCLetsDesperateTacticsCancelImmunityToAttrition() {
        var scn = cannonAtCantinaWith();
        var tactics = scn.GetLSCard("tactics");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), vader);
        scn.MoveCardsToHand(tactics);
        initiateBattle(scn);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        scn.LSPlayCard(tactics);
        scn.PassAllResponses();
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }
}
