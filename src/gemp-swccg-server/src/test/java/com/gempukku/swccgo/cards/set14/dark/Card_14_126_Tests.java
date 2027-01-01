package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "1_149");
                    put("han", "1_11");
                    put("mynock", "4_4");
                }},
                new HashMap<>() {{
                    put("cannon", "14_126");
                    put("aat", "14_120");
                    put("pilot", "14_74");
                    put("atst", "8_171");
                    put("trooper", "1_194");
                    put("landing", "11_92");
                }},
                20, 20,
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
    public void AATLaserCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("AAT Laser Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
    }

    private void Fire(VirtualTableScenario scn, PhysicalCardImpl target, int destiny, int expectedForce) {
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var han = scn.GetLSCard("han");
        var cannon = scn.GetDSCard("cannon");
        var aat = scn.GetDSCard("aat");
        var pilot = scn.GetDSCard("pilot");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aat, luke, speeder);
        scn.BoardAsPilot(aat, pilot);
        scn.BoardAsPilot(speeder, han);
        scn.AttachCardsTo(aat, cannon);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(cannon, "Fire at character or vehicle");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - expectedForce, scn.GetDSForcePileCount());
    }

    @Test
    public void AATLaserCannonDeploysOnlyOnYourAatForFree() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var aat = scn.GetDSCard("aat");
        var atst = scn.GetDSCard("atst");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aat, atst);
        scn.MoveCardsToDSHand(cannon);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannon);
        assertTrue(scn.DSHasCardChoiceAvailable(aat));
        assertTrue(scn.DSHasCardChoiceNotAvailable(atst));
        scn.DSChooseCard(aat);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(aat, cannon));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AATLaserCannonCharacterIsLostForOneForceWhenDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        Fire(scn, luke, 4, 1);
        assertTrue(scn.GetLSLostPile().contains(luke));
    }

    @Test
    public void AATLaserCannonCharacterIsNotLostWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        Fire(scn, luke, 3, 1);
        assertAtLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void AATLaserCannonVehicleIsLostForFreeWhenDestinyPlusThreeIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var han = scn.GetLSCard("han");

        Fire(scn, speeder, 3, 0);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(speeder));
    }

    @Test
    public void AATLaserCannonVehicleIsNotLostWhenDestinyPlusThreeEqualsDefenseValue() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");

        Fire(scn, speeder, 2, 0);
        assertAtLocation(scn.GetDSStartingLocation(), speeder);
    }

    @Test
    public void AATLaserCannonCreatureIsLostForFree() {
        var scn = GetScenario();
        var mynock = scn.GetLSCard("mynock");
        var cannon = scn.GetDSCard("cannon");
        var aat = scn.GetDSCard("aat");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aat, mynock);
        scn.BoardAsPilot(aat, pilot);
        scn.AttachCardsTo(aat, cannon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "attack");
        scn.PassAllResponses();
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(cannon, "Fire at creature");
        scn.DSChooseCard(mynock);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(mynock));
    }

    @Test
    public void AATLaserCannonMayTargetCharacterInBattleAtAdjacentSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var cannon = scn.GetDSCard("cannon");
        var aat = scn.GetDSCard("aat");
        var pilot = scn.GetDSCard("pilot");
        var trooper = scn.GetDSCard("trooper");
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLocation(landing, aat);
        scn.BoardAsPilot(aat, pilot);
        scn.AttachCardsTo(aat, cannon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(cannon, "Fire at character or vehicle");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(luke));
    }
}
