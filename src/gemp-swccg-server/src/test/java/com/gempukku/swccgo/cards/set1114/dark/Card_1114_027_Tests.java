package com.gempukku.swccgo.cards.set1114.dark;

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

public class Card_1114_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("warrior", "1_28");
                    put("rifle", "1_153");
                    put("ship", "1_146");
                    put("shipWeapon", "1_158");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("card", "1114_27");
                    put("warrior", "1_194");
                    put("rifle", "1_312");
                    put("target", "1_304");
                    put("ownShip", "1_301");
                    put("pilot", "1_180");
                    put("big", "1_168");
                    put("admiral", "9_97");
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
    public void ICantShakeHimVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("card").getBlueprint();
        assertEquals("I Can't Shake Him!", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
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
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String WEAPONS = "Affect opponent's weapons";
    private static final String DEPLOY = "Deploy Imperial from Reserve Deck";

    /** The opponent's turn has reached the deploy phase and the opponent has passed once. */
    private VirtualTableScenario opponentsDeployPhase(VirtualTableScenario scn) {
        scn.MoveCardsToHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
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
        scn.MoveCardsToLocation(site, scn.GetDSCard("warrior"), scn.GetLSCard("warrior"));
        scn.AttachCardsTo(scn.GetDSCard("warrior"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("warrior"), scn.GetLSCard("rifle"));
        return scn;
    }

    /** The opponent fires a blaster rifle (2 Force) after the Interrupt, and returns the Force used for it. */
    private int forceUsedToFire(boolean playCard) {
        var scn = opponentsDeployPhase(warriorsAtSite());
        if (playCard) {
            scn.DSPlayCardAndPassResponses(scn.GetDSCard("card"), WEAPONS);
        }
        scn.LSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("warrior"));
        scn.PassAllResponses();
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void ICantShakeHimVMakesOpponentUseOneMoreForceToFireWeapon() {
        assertEquals(2, forceUsedToFire(false));
        assertEquals(3, forceUsedToFire(true));
    }

    @Test
    public void ICantShakeHimVDoesNotMakeYouUseMoreForceToFireWeapon() {
        var scn = opponentsDeployPhase(warriorsAtSite());
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("card"), WEAPONS);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        scn.DSActivateForceCheat(6);
        scn.LSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("warrior"));
        scn.PassAllResponses();
        assertEquals(before - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ICantShakeHimVWearsOffAtEndOfTurn() {
        var scn = opponentsDeployPhase(warriorsAtSite());
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("card"), WEAPONS);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("warrior"));
        scn.PassAllResponses();
        assertEquals(before - 2, scn.GetLSForcePileCount());
    }

    /** The opponent fires a starship weapon that needs more than the target's defense value; the draw is one higher than that. */
    private boolean starshipHit(boolean playCard) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("target"), scn.GetLSCard("ship"));
        scn.AttachCardsTo(scn.GetLSCard("ship"), scn.GetLSCard("shipWeapon"));
        opponentsDeployPhase(scn);
        if (playCard) {
            scn.DSPlayCardAndPassResponses(scn.GetDSCard("card"), WEAPONS);
        }
        scn.LSActivateForceCheat(6);
        passUntilBattlePhase(scn);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("shipWeapon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("target"));
        scn.PassAllResponses();
        return scn.GetDSCard("target").isHit();
    }

    @Test
    public void ICantShakeHimVSubtractsOneFromOpponentsStarshipWeaponDestinyDraws() {
        assertTrue(starshipHit(false));
        assertFalse(starshipHit(true));
    }

    private VirtualTableScenario starshipAtSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("ownShip"));
        return scn;
    }

    @Test
    public void ICantShakeHimVDeploysLowAbilityNonAdmiralAboardYourStarshipDuringOpponentsDeployPhase() {
        var scn = opponentsDeployPhase(starshipAtSystem());
        scn.DSActivateForceCheat(5);
        // The decision on screen was made before the Force was activated
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("pilot"), scn.GetDSCard("big"), scn.GetDSCard("admiral"));
        scn.DSPlayCard(scn.GetDSCard("card"), DEPLOY);
        scn.PassAllResponses();
        assertTrue(canSelect(scn, scn.GetDSCard("pilot")));
        assertFalse(canSelect(scn, scn.GetDSCard("big")));
        assertFalse(canSelect(scn, scn.GetDSCard("admiral")));
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("ownShip"), scn.GetDSCard("pilot")));
    }

    @Test
    public void ICantShakeHimVMayNotDeployDuringYourDeployPhaseOrWithoutAStarship() {
        var scn = starshipAtSystem();
        scn.MoveCardsToHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), DEPLOY));

        scn = GetScenario();
        scn.StartGame();
        opponentsDeployPhase(scn);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), DEPLOY));
    }
}
