package com.gempukku.swccgo.cards.set601.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_135_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("chewie", "601_135");
                    put("falcon", "1_143");
                    put("bespin", "5_76");
                    put("pilot", "7_38");
                    put("copilot", "7_38");
                }},
                new HashMap<>()
                {{
                    put("cruiser", "7_304");
                    put("wooof", "201_27");
                    put("igar", "6_103");
                    put("attack", "7_248");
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
    public void ChewieStatsAndKeywordsAreCorrect() {
        /**
         * Title: Chewie
         * Side: Light
         * Type: Character
         * Subtype: Rebel
         * Uniqueness: Unique
         * Destiny: 1
         * Deploy: 3
         * Power: 6
         * Ability: 2
         * Landspeed: 1
         * Forfeit: 6
         * Icons: Pilot Warrior Premium (icon)|Premium
         * Lore: Loyal Wookiee companion of Captain Han Solo. Co-pilot of the ''Millennium Falcon''. Leia referred to him as a ‘walking carpet’.
         * Game Text: [Pilot] 3. While piloting Falcon, it is maneuver +2, Chewie (V) (Virtual Block 2){{!}}Chewie
         *              draws one battle destiny if unable to otherwise, and your battle destiny draws (and total
         *              battle destiny) at same system may not be modified, canceled, or reset by opponent.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("chewie").getBlueprint();

        assertEquals("Chewie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
            add(Icon.REBEL);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CHEWIE);
        }});
        assertEquals(Species.WOOKIEE, card.getSpecies());
    }

    @Test
    public void ChewieAddsThreeToPowerAndTwoToManeuverWhilePilotingFalcon() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon);
        scn.BoardAsPilot(falcon, chewie);
        assertEquals(6, scn.GetPower(falcon));
        //Millennium Falcon is power 3 and maneuver 4
        assertEquals(6, scn.GetManeuver(falcon));
    }

    @Test
    public void ChewieDrawsOneBattleDestinyIfUnableToOtherwiseWhilePilotingFalcon() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");
        var cruiser = scn.GetDSCard("cruiser");
        var wooof = scn.GetDSCard("wooof");
        var igar = scn.GetDSCard("igar");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon, cruiser);
        scn.BoardAsPilot(falcon, chewie);
        scn.BoardAsPilot(cruiser, wooof, igar);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bespin);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    private boolean IsOfferedCancelOfDestinyDraw(VirtualTableScenario scn) {
    var bespin = scn.GetLSCard("bespin");
    var cruiser = scn.GetDSCard("cruiser");
    var attack = scn.GetDSCard("attack");
    scn.MoveLocationToTable(bespin);
    scn.MoveCardsToLocation(bespin, scn.GetLSCard("falcon"), cruiser);
    scn.BoardAsPilot(cruiser, scn.GetDSCard("igar"));
    scn.MoveCardsToDSHand(attack);
    scn.DSActivateForceCheat(8);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(bespin);
    scn.PassAllResponses();
    scn.PassWeaponsSegmentActions();
    scn.PassPowerSegmentActions();
    scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
    scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
    scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
    scn.PrepareLSDestiny(3);
    scn.LSChooseYes();
    scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
    scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    return scn.DSCardPlayAvailable(attack);
    }
    private int DrawFiveAgainstWooof(VirtualTableScenario scn) {
    var bespin = scn.GetLSCard("bespin");
    var falcon = scn.GetLSCard("falcon");
    var cruiser = scn.GetDSCard("cruiser");
    scn.MoveLocationToTable(bespin);
    scn.MoveCardsToLocation(bespin, falcon, cruiser);
    scn.BoardAsPilot(cruiser, scn.GetDSCard("wooof"), scn.GetDSCard("igar"));
    scn.DSActivateForceCheat(8);
    scn.SkipToPhase(Phase.BATTLE);
    scn.DSInitiateBattle(bespin);
    scn.PassAllResponses();
    scn.PrepareLSDestiny(5);
    scn.SkipToEndOfPowerSegment(true);
    return scn.GetLSTotalDestiny();
    }

    @Test
    public void ChewieStopsOpponentFromModifyingBattleDestinyDrawsWhilePilotingFalcon() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();

        scn.BoardAsPilot(falcon, chewie);
        //Wooof makes each draw -1
        assertEquals(5, DrawFiveAgainstWooof(scn));
    }

    @Test
    public void ChewieLetsOpponentModifyBattleDestinyDrawsWhenNotPilotingFalcon() {
        var scn = GetScenario();

        var pilot = scn.GetLSCard("pilot");
        var copilot = scn.GetLSCard("copilot");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();

        scn.BoardAsPilot(falcon, pilot, copilot);
        assertEquals(4, DrawFiveAgainstWooof(scn));
    }

    @Test
    public void ChewieStopsOpponentFromCancelingBattleDestinyDrawsWhilePilotingFalcon() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();

        scn.BoardAsPilot(falcon, chewie);
        assertFalse(IsOfferedCancelOfDestinyDraw(scn));
    }

    @Test
    public void ChewieLetsOpponentCancelBattleDestinyDrawsWhenNotPilotingFalcon() {
        var scn = GetScenario();

        var pilot = scn.GetLSCard("pilot");
        var copilot = scn.GetLSCard("copilot");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();

        scn.BoardAsPilot(falcon, pilot, copilot);
        assertTrue(IsOfferedCancelOfDestinyDraw(scn));
    }

    @Test
    public void ChewieProtectsBattleDestinyFromOpponentOnly() {
        var scn = GetScenario();

        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");
        var bespin = scn.GetLSCard("bespin");
        var cruiser = scn.GetDSCard("cruiser");
        var wooof = scn.GetDSCard("wooof");
        var igar = scn.GetDSCard("igar");

        scn.StartGame();

        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon, cruiser);
        scn.BoardAsPilot(falcon, chewie);
        scn.BoardAsPilot(cruiser, wooof, igar);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bespin);
        scn.PassAllResponses();
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.mayNotModifyTotalBattleDestiny(scn.gameState(), scn.LS, scn.DS));
        assertTrue(modifiers.mayNotResetTotalBattleDestiny(scn.gameState(), scn.LS, scn.DS));
        assertTrue(modifiers.mayNotResetBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS));
        assertFalse(modifiers.mayNotModifyTotalBattleDestiny(scn.gameState(), scn.LS, scn.LS));
        assertFalse(modifiers.mayNotModifyTotalBattleDestiny(scn.gameState(), scn.DS, scn.LS));
    }
}
