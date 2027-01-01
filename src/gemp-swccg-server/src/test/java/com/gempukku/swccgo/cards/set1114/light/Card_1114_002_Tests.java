package com.gempukku.swccgo.cards.set1114.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1114_2");
                    put("warrior", "1_28");
                    put("rifle", "1_153");
                    put("target", "1_146");
                    put("ownShip", "1_143");
                    put("pilot", "1_3");
                    put("big", "1_19");
                    put("admiral", "203_9");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("warrior", "1_194");
                    put("rifle", "1_312");
                    put("ship", "1_301");
                    put("shipWeapon", "1_323");
                }},
                30, 30,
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
    public void AntillesManeuverVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("card").getBlueprint();
        assertEquals("Antilles Maneuver", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(5, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.LSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.LSGetADParamAsList("selectable").get(index));
    }

    private static final String WEAPONS = "Affect opponent's weapons";
    private static final String DEPLOY = "Deploy Rebel from Reserve Deck";

    /** The opponent's turn has reached the deploy phase and the opponent has passed once. */
    private VirtualTableScenario opponentsDeployPhase(VirtualTableScenario scn) {
        scn.MoveCardsToHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        return scn;
    }

    private void passUntilBattlePhase(VirtualTableScenario scn) {
        while (scn.GetCurrentPhase() == Phase.DEPLOY) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
    }

    /** Both players have an armed warrior at the site. */
    private VirtualTableScenario warriorsAtSite() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("warrior"), scn.GetDSCard("warrior"));
        scn.AttachCardsTo(scn.GetLSCard("warrior"), scn.GetLSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("warrior"), scn.GetDSCard("rifle"));
        return scn;
    }

    /** The opponent fires a blaster rifle (2 Force) after the Interrupt, and returns the Force used for it. */
    private int forceUsedToFire(boolean playCard) {
        var scn = opponentsDeployPhase(warriorsAtSite());
        if (playCard) {
            scn.LSPlayCardAndPassResponses(scn.GetLSCard("card"), WEAPONS);
        }
        scn.DSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void AntillesManeuverVMakesOpponentUseOneMoreForceToFireWeapon() {
        assertEquals(2, forceUsedToFire(false));
        assertEquals(3, forceUsedToFire(true));
    }

    @Test
    public void AntillesManeuverVDoesNotMakeYouUseMoreForceToFireWeapon() {
        var scn = opponentsDeployPhase(warriorsAtSite());
        scn.LSPlayCardAndPassResponses(scn.GetLSCard("card"), WEAPONS);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("warrior"));
        scn.PassAllResponses();
        assertEquals(before - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void AntillesManeuverVWearsOffAtEndOfTurn() {
        var scn = opponentsDeployPhase(warriorsAtSite());
        scn.LSPlayCardAndPassResponses(scn.GetLSCard("card"), WEAPONS);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        assertEquals(before - 2, scn.GetDSForcePileCount());
    }

    /** The opponent fires a starship weapon that needs more than the target's defense value; the draw is one higher than that. */
    private boolean starshipHit(boolean playCard) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("target"), scn.GetDSCard("ship"));
        scn.AttachCardsTo(scn.GetDSCard("ship"), scn.GetDSCard("shipWeapon"));
        opponentsDeployPhase(scn);
        if (playCard) {
            scn.LSPlayCardAndPassResponses(scn.GetLSCard("card"), WEAPONS);
        }
        scn.DSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("shipWeapon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("target"));
        scn.PassAllResponses();
        return scn.GetLSCard("target").isHit();
    }

    @Test
    public void AntillesManeuverVSubtractsOneFromOpponentsStarshipWeaponDestinyDraws() {
        assertTrue(starshipHit(false));
        assertFalse(starshipHit(true));
    }

    private VirtualTableScenario starshipAtSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ownShip"));
        return scn;
    }

    @Test
    public void AntillesManeuverVDeploysLowAbilityNonAdmiralAboardYourStarshipDuringOpponentsDeployPhase() {
        var scn = opponentsDeployPhase(starshipAtSystem());
        scn.LSActivateForceCheat(5);
        // The decision on screen was made before the Force was activated
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("pilot"), scn.GetLSCard("big"), scn.GetLSCard("admiral"));
        scn.LSPlayCard(scn.GetLSCard("card"), DEPLOY);
        scn.PassAllResponses();
        assertTrue(canSelect(scn, scn.GetLSCard("pilot")));
        assertFalse(canSelect(scn, scn.GetLSCard("big")));
        assertFalse(canSelect(scn, scn.GetLSCard("admiral")));
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("ownShip"), scn.GetLSCard("pilot")));
    }

    @Test
    public void AntillesManeuverVMayNotDeployDuringYourDeployPhaseOrWithoutAStarship() {
        var scn = starshipAtSystem();
        scn.MoveCardsToHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), DEPLOY));

        scn = GetScenario();
        scn.StartGame();
        opponentsDeployPhase(scn);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), DEPLOY));
    }
}
