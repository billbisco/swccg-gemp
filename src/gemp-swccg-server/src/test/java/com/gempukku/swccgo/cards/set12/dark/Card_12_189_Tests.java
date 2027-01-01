package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_189_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("speeder", "1_149");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("rifle", "12_189");
                    put("stormtrooper", "1_194");
                    put("droid", "14_80");
                    put("jawa", "1_182");
                    put("mynock", "4_110");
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
    public void NabooBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rifle").getBlueprint();

        assertEquals("Naboo Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    private void FireAtLuke(VirtualTableScenario scn, PhysicalCardImpl shooter, int destiny) {
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var rifle = scn.GetDSCard("rifle");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shooter, stormtrooper, luke, speeder);
        scn.AttachCardsTo(shooter, rifle);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(rifle, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, speeder));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void NabooBlasterRifleDeploysOnYourWarriorOrBattleDroidForOneForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetDSCard("rifle");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var droid = scn.GetDSCard("droid");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, droid, jawa, luke);
        scn.MoveCardsToDSHand(rifle);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(rifle);
        assertTrue(scn.DSHasCardChoicesAvailable(stormtrooper, droid));
        assertTrue(scn.DSHasCardChoicesNotAvailable(jawa, luke));
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(droid, rifle));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void NabooBlasterRifleHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        FireAtLuke(scn, stormtrooper, 3);
        assertTrue(luke.isHit());
    }

    @Test
    public void NabooBlasterRifleMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        FireAtLuke(scn, stormtrooper, 2);
        assertFalse(luke.isHit());
    }

    @Test
    public void NabooBlasterRifleMayBeFiredByBattleDroid() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");

        FireAtLuke(scn, droid, 3);
        assertTrue(luke.isHit());
    }

    @Test
    public void NabooBlasterRifleMayTargetCreature() {
        var scn = GetScenario();
        var rifle = scn.GetDSCard("rifle");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var mynock = scn.GetDSCard("mynock");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, mynock);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "attack");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(mynock);
        scn.PassAllResponses();
        assertTrue(mynock.isHit());
    }
}
