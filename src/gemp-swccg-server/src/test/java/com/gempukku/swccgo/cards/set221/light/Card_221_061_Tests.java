package com.gempukku.swccgo.cards.set221.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_221_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("armor", "221_61");
                    put("trooper", "210_9");
                    put("trooper2", "210_9");
                    put("rebel", "1_28");
                    put("mace", "12_13");
                    put("cody", "200_6");
                }},
                new HashMap<>()
                {{
                    put("beaten", "5_163");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("sense", "1_267");
                    put("dstrooper", "1_194");
                    put("choke", "1_265");
                    put("lightning", "9_136");
                    put("emperor", "9_109");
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
    public void GenerationOneArmorAlwaysHoldsUpStatsAndKeywordsAreCorrect() {
        /**
         * Title: Generation One Armor Always Holds Up
         * Side: Light
         * Type: Interrupt
         * Subtype: Used Interrupt
         * Uniqueness: Unrestricted
         * Destiny: 4
         * Icons: Clone Army
         * Lore: Blank.
         * Game Text: For remainder of turn, your clones are armor +2. OR Cancel You Are Beaten. OR If your clone in
         *              battle, cancel an attempt by opponent to target your character to be lost. [Immune to Sense.]
         *              OR If you just drew a clone for destiny, add 1 to that destiny.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("armor").getBlueprint();

        assertEquals("Generation One Armor Always Holds Up", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpMakesYourClonesArmorPlusTwo() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var rebel = scn.GetLSCard("rebel");
        var cody = scn.GetLSCard("cody");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, trooper, rebel);
        scn.MoveCardsToLSHand(armor, trooper2);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(armor, "armor");
        scn.PassAllResponses();
        assertEquals(5, scn.GetArmor(trooper));
        assertInZone(Zone.USED_PILE, armor);
        //a clone deployed later this turn
        scn.DSPass();
        scn.LSDeployCard(trooper2);
        scn.LSChooseCard(marketplace);
        scn.PassAllResponses();
        assertEquals(5, scn.GetArmor(trooper2));
        scn.SkipToDSTurn();
        assertEquals(3, scn.GetArmor(trooper));
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpAddsOneToDestinyWhenYouDrawClone() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var mace = scn.GetLSCard("mace");
        var trooper = scn.GetLSCard("trooper");
        var cody = scn.GetLSCard("cody");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, mace, vader);
        scn.MoveCardsToLSHand(armor);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        //Clone Trooper is destiny 3
        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSPlayCard(armor);
        scn.PassAllResponses();
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpDoesNotAddToDestinyWhenYouDrawAnotherCard() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var mace = scn.GetLSCard("mace");
        var vader = scn.GetDSCard("vader");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, mace, vader);
        scn.MoveCardsToLSHand(armor);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareLSDestiny(3);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        PassAllResponsesNeverOffering(scn, armor);
        assertInHand(armor);
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpCancelsYouAreBeaten() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var rebel = scn.GetLSCard("rebel");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var sense = scn.GetDSCard("sense");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, rebel, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToLSHand(armor);
        scn.MoveCardsToDSHand(beaten);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten, "Prevent");
        scn.DSChooseCard(rebel);
        scn.PassForceUseResponses();
        scn.LSPlayCard(armor);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beaten);
        assertInZone(Zone.USED_PILE, armor);
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpCancelsTargetingOfYourCharacterToBeLostWhileCloneInBattle() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetLSCard("trooper");
        var emperor = scn.GetDSCard("emperor");
        var lightning = scn.GetDSCard("lightning");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, rebel, trooper, emperor);
        scn.MoveCardsToLSHand(armor);
        scn.MoveCardsToDSHand(lightning);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPlayCard(lightning, "LOST");
        scn.DSChooseCard(emperor);
        scn.DSChooseCard(rebel);
        scn.PassResponses("ATTRIBUTE_RESET");
        scn.LSPlayCard(armor);
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertAtLocation(marketplace, rebel);
        assertInZone(Zone.USED_PILE, armor);
    }

    @Test
    public void GenerationOneArmorAlwaysHoldsUpDoesNotCancelTargetingWithoutCloneInBattle() {
        var scn = GetScenario();

        var armor = scn.GetLSCard("armor");
        var rebel = scn.GetLSCard("rebel");
        var emperor = scn.GetDSCard("emperor");
        var lightning = scn.GetDSCard("lightning");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, rebel, emperor);
        scn.MoveCardsToLSHand(armor);
        scn.MoveCardsToDSHand(lightning);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPlayCard(lightning, "LOST");
        scn.DSChooseCard(emperor);
        scn.DSChooseCard(rebel);
        scn.PrepareDSDestiny(3);
        PassAllResponsesNeverOffering(scn, armor);
        assertInHand(armor);
        assertInZone(Zone.LOST_PILE, rebel);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
