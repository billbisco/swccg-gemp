package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("knight", "9_24");
                    put("kenobi", "1_21");
                    put("saber", "1_155");
                    put("rifle", "1_152");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>()
                {{
                    put("ponda", "601_22");
                    put("dstrooper", "1_194");
                    put("smuggler", "201_27");
                    put("fighter", "1_300");
                    put("bespin", "5_164");
                    put("vader", "1_168");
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
    public void PondaBabaStatsAndKeywordsAreCorrect() {
        /**
         * Title: Ponda Baba
         * Side: Dark
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Landspeed: 1
         * Forfeit: 3
         * Icons: Pilot Warrior
         * Lore: A male Quara (or fingered Aqualish). Thug, smuggler and partner of Dr. Evazan. Has a poor quality cybernetic arm replacement.
         * Game Text: [Pilot] 2. Game text of non-Jedi Luke (V){{!}}Luke (or a lightsaber he is using) may not target
         *              aliens here. During battle, if with a smuggler, may add a destiny to attrition (+2 if with
         *              your smuggler) or make that smuggler forfeit = 0.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("ponda").getBlueprint();

        assertEquals("Ponda Baba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>());
        assertEquals(Species.AQUALISH, card.getSpecies());
    }

    @Test
    public void PondaBabaAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();

        var ponda = scn.GetDSCard("ponda");
        var fighter = scn.GetDSCard("fighter");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, fighter);
        scn.BoardAsPilot(fighter, ponda);
        //Black 3 is power 1
        assertEquals(3, scn.GetPower(fighter));
    }

    private void LSTakesAimAtPonda(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl weapon) {
    var marketplace = scn.GetDSCard("starting-location");
    scn.MoveCardsToLocation(marketplace, shooter, scn.GetDSCard("ponda"), scn.GetDSCard("dstrooper"));
    scn.AttachCardsTo(shooter, weapon);
    scn.LSActivateForceCheat(4);
    scn.DSActivateForceCheat(4);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(marketplace);
    scn.PassAllResponses();
    scn.DSPass();
    scn.LSUseCardAction(weapon);
    }

    @Test
    public void PondaBabaStopsLightsaberOfNonJediLukeTargetingAliensHere() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var ponda = scn.GetDSCard("ponda");
        var dstrooper = scn.GetDSCard("dstrooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), vader);
        LSTakesAimAtPonda(scn, luke, saber);
        assertTrue(scn.LSHasCardChoiceAvailable(dstrooper));
        assertFalse(scn.LSHasCardChoiceAvailable(ponda));
    }

    @Test
    public void PondaBabaLetsLightsaberOfOtherCharacterTargetAliensHere() {
        var scn = GetScenario();

        var kenobi = scn.GetLSCard("kenobi");
        var saber = scn.GetLSCard("saber");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        LSTakesAimAtPonda(scn, kenobi, saber);
        assertTrue(scn.LSHasCardChoiceAvailable(ponda));
    }

    @Test
    public void PondaBabaLetsLightsaberOfJediLukeTargetAliensHere() {
        var scn = GetScenario();

        var knight = scn.GetLSCard("knight");
        var saber = scn.GetLSCard("saber");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        LSTakesAimAtPonda(scn, knight, saber);
        assertTrue(scn.LSHasCardChoiceAvailable(ponda));
    }

    @Test
    public void PondaBabaLetsNonLightsaberWeaponOfLukeTargetAliensHere() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        LSTakesAimAtPonda(scn, luke, rifle);
        assertTrue(scn.LSHasCardChoiceAvailable(ponda));
    }

    private void StartBattle(VirtualTableScenario scn, PhysicalCardImpl... cards) {
    var marketplace = scn.GetDSCard("starting-location");
    scn.MoveCardsToLocation(marketplace, cards);
    scn.DSActivateForceCheat(4);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(marketplace);
    scn.PassAllResponses();
    }

    @Test
    public void PondaBabaDoesNothingInBattleWithoutSmuggler() {
        var scn = GetScenario();

        var trooper = scn.GetLSCard("trooper");
        var ponda = scn.GetDSCard("ponda");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        StartBattle(scn, ponda, dstrooper, trooper);
        assertFalse(scn.DSCardActionAvailable(ponda));
    }

    @Test
    public void PondaBabaReducesForfeitOfSmugglerInBattleOncePerBattle() {
        var scn = GetScenario();

        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        StartBattle(scn, ponda, han, trooper);
        scn.DSUseCardAction(ponda, "Reset smuggler's forfeit to 0");
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(ponda));
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(han));
        scn.LSPass();
        //he may not also add the destiny
        assertFalse(scn.DSCardActionAvailable(ponda));
    }

    @Test
    public void PondaBabaAddsDestinyToAttritionWithOpponentsSmuggler() {
        var scn = GetScenario();

        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var ponda = scn.GetDSCard("ponda");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        StartBattle(scn, ponda, vader, han, leia);
        //battle destiny of 3, +1 from Vader, and the destiny of 4
        assertEquals(8, AttritionAfterAddingDestiny(scn));
    }

    @Test
    public void PondaBabaAddsDestinyAndTwoToAttritionWithYourSmuggler() {
        var scn = GetScenario();

        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var ponda = scn.GetDSCard("ponda");
        var smuggler = scn.GetDSCard("smuggler");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        StartBattle(scn, ponda, smuggler, vader, trooper, leia);
        assertEquals(10, AttritionAfterAddingDestiny(scn));
    }

    private int AttritionAfterAddingDestiny(VirtualTableScenario scn) {
    scn.DSUseCardAction(scn.GetDSCard("ponda"), "Add one destiny to attrition");
    scn.PassAllResponses();
    scn.PassWeaponsSegmentActions();
    scn.PassPowerSegmentActions();
    scn.PrepareDSDestiny(4);
    scn.PrepareDSDestiny(3);
    scn.PassAllResponses();
    scn.DSChooseYes();
    scn.PassAllResponses();
    scn.LSChooseNo();
    scn.PassAllResponses();
    return (int) scn.game().getModifiersQuerying().getTotalAttrition(scn.gameState(), scn.LS);
    }
}
