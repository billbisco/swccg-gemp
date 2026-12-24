package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("boba", "217_31");
                    put("rebel", "1_28");
                    put("fighter", "14_58");
                    put("bespin", "5_76");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("second", "1_194");
                    put("hiddenweapons", "6_154");
                    put("chamber", "6_162");
                    put("fett", "5_91");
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
    public void BobaStatsAndKeywordsAreCorrect() {
        /**
         * Title: Boba
         * Side: Light
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Armor: 5
         * Landspeed: 1
         * Forfeit: 6
         * Icons: Pilot Warrior
         * Lore: Mandalorian.
         * Game Text: [Pilot] 3. Deploys free to opponent’s Audience Chamber. While opponent has more characters here
         *              than you, adds one battle destiny. Opponent’s characters of lesser ability are power -1 here.
         *              Immune to Hidden Weapons.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("boba").getBlueprint();

        assertEquals("Boba", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BOBA_FETT);
        }});
        assertEquals(Species.MANDALORIAN, card.getSpecies());
    }

    private int CostToDeployBobaTo(VirtualTableScenario scn, PhysicalCardImpl site) {
    var boba = scn.GetLSCard("boba");
    scn.MoveCardsToLSHand(boba);
    scn.LSActivateForceCheat(8);
    scn.SkipToLSTurn(Phase.DEPLOY);
    int force = scn.GetLSForcePileCount();
    scn.LSDeployCard(boba);
    scn.LSChooseCard(site);
    scn.PassAllResponses();
    assertAtLocation(site, boba);
    return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BobaDeploysFreeToOpponentsAudienceChamber() {
        var scn = GetScenario();

        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();

        scn.MoveLocationToTable(chamber);
        assertEquals(0, CostToDeployBobaTo(scn, chamber));
    }

    @Test
    public void BobaDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        var chamber = scn.GetDSCard("chamber");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(chamber);
        assertEquals(4, CostToDeployBobaTo(scn, marketplace));
    }

    @Test
    public void BobaAddsBattleDestinyWhileOpponentHasMoreCharactersHere() {
        var scn = GetScenario();

        var boba = scn.GetLSCard("boba");
        var trooper = scn.GetDSCard("trooper");
        var second = scn.GetDSCard("second");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, boba, trooper, second);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void BobaAddsNoBattleDestinyWhileCharactersAreEqual() {
        var scn = GetScenario();

        var boba = scn.GetLSCard("boba");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, boba, trooper);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void BobaMakesOpponentsCharactersOfLesserAbilityHerePowerMinusOne() {
        var scn = GetScenario();

        var boba = scn.GetLSCard("boba");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var second = scn.GetDSCard("second");
        var marketplace = scn.GetDSCard("starting-location");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, boba, rebel, trooper, vader);
        scn.MoveCardsToLocation(chasm, second);
        assertEquals(0, scn.GetPower(trooper));
        assertEquals(6, scn.GetPower(vader));
        assertEquals(1, scn.GetPower(rebel));
        assertEquals(1, scn.GetPower(second));
    }

    @Test
    public void BobaAddsThreeToPowerOfAnythingBobaPilots() {
        var scn = GetScenario();

        var boba = scn.GetLSCard("boba");
        var fighter = scn.GetLSCard("fighter");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, fighter);
        scn.BoardAsPilot(fighter, boba);
        //Bravo Fighter is power 2
        assertEquals(5, scn.GetPower(fighter));
    }

    @Test
    public void BobaIsImmuneToHiddenWeapons() {
        var scn = GetScenario();

        var boba = scn.GetLSCard("boba");
        var rebel = scn.GetLSCard("rebel");
        var hiddenweapons = scn.GetDSCard("hiddenweapons");
        var fett = scn.GetDSCard("fett");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLocation(marketplace, boba, rebel, fett);
        scn.MoveCardsToDSHand(hiddenweapons);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.DSPlayCard(hiddenweapons);
        assertTrue(scn.DSHasCardChoiceAvailable(rebel));
        assertFalse(scn.DSHasCardChoiceAvailable(boba));
    }
}
