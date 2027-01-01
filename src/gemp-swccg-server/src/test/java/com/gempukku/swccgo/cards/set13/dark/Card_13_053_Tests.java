package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Aurra Sing's Blaster Rifle */
public class Card_13_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("aurra", "11_51"); // Aurra Sing
                    put("storm", "1_194"); // Stormtrooper
                    put("card", "13_53"); // Aurra Sing's Blaster Rifle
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
    public void AurraSingsBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Aurra Sing's Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }
    @Test
    public void AurraSingsBlasterRifleDeploysOnAurraSingOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("aurra"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("aurra"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }
    private float JediImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("jedi"));
    }
    private VirtualTableScenario FireAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        if (target.equals("jedi")) assertTrue(JediImmunity(scn) > 0);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }
    @Test
    public void AurraSingsBlasterRifleHitsJediWhoLosesImmunityAndHasPowerZero() {
        var scn = FireAt("jedi", 6);
        assertTrue(scn.GetLSCard("jedi").isHit());
        assertEquals(0, JediImmunity(scn), scn.epsilon);
        assertEquals(0, scn.GetPower(scn.GetLSCard("jedi")));
    }
    @Test
    public void AurraSingsBlasterRifleMissedTargetStillLosesImmunityToAttrition() {
        var scn = FireAt("jedi", 5);
        assertFalse(scn.GetLSCard("jedi").isHit());
        assertEquals(0, JediImmunity(scn), scn.epsilon);
        assertTrue(scn.GetPower(scn.GetLSCard("jedi")) > 0);
    }
    @Test
    public void AurraSingsBlasterRifleDoesNotChangePowerOfNonJediItHits() {
        var scn = FireAt("luke", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }
}
