package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_112_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("stun", "112_19");
                    put("vader", "1_168");
                    put("eg6", "1_175");
                    put("rat", "7_215");
                    put("rancor", "6_139");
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
    public void StunBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stun").getBlueprint();

        assertEquals("Stun Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void StunBlasterDeploysOnlyOnYourWarrior() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var stun = scn.GetDSCard("stun");
        var vader = scn.GetDSCard("vader");
        var eg6 = scn.GetDSCard("eg6");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(stun);
        scn.MoveCardsToLocation(dsLocation, vader, scn.GetDSFiller(1), eg6, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stun);
        assertTrue(scn.DSHasCardChoicesAvailable(vader, scn.GetDSFiller(1)));
        assertFalse(scn.DSHasCardChoiceAvailable(eg6));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
    }

    /** A Stormtrooper fires at Luke (defense value 4), who carries a Blaster Rifle. */
    private void FireAtLuke(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var stun = scn.GetDSCard("stun");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scn.GetDSFiller(1), luke);
        scn.AttachCardsTo(scn.GetDSFiller(1), stun);
        scn.AttachCardsTo(luke, rifle);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(stun);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void StunBlasterReturnsCharacterAndCardsOnHimToHandIfDestinyPlusOneIsGreaterThanDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        FireAtLuke(scn, 4);
        assertInHand(luke, rifle);
    }

    @Test
    public void StunBlasterHasNoEffectIfDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        FireAtLuke(scn, 3);
        assertAtLocation(dsLocation, luke);
        assertTrue(scn.IsAttachedTo(luke, rifle));
    }

    /** A Stormtrooper attacks the creature and fires at it. */
    private void FireAtCreature(VirtualTableScenario scn, PhysicalCardImpl creature, int destiny) {
        var stun = scn.GetDSCard("stun");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scn.GetDSFiller(1), creature);
        scn.AttachCardsTo(scn.GetDSFiller(1), stun);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(creature, "Initiate attack");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(stun);
        scn.DSChooseCard(creature);
        scn.PassAllResponses();
    }

    @Test
    public void StunBlasterMakesCreatureLostIfDestinyPlusThreeIsGreaterThanDefenseValue() {
        var scn = GetScenario();
        var rat = scn.GetDSCard("rat");

        scn.StartGame();
        int needed = scn.GetDefense(rat) - 2;
        FireAtCreature(scn, rat, needed);
        assertInZone(Zone.LOST_PILE, rat);
    }

    @Test
    public void StunBlasterMayNotBeFiredAtRancor() {
        var scn = GetScenario();
        var stun = scn.GetDSCard("stun");
        var rancor = scn.GetDSCard("rancor");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, scn.GetDSFiller(1), rancor);
        scn.AttachCardsTo(scn.GetDSFiller(1), stun);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(rancor, "Initiate attack");
        scn.PassAllResponses();
        assertFalse(scn.DSCardActionAvailable(stun));
    }
}
