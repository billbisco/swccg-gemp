package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Enhanced Proton Torpedoes */
public class Card_9_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_88"); // Enhanced Proton Torpedoes
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                    put("bwing", "9_63"); // Blue Squadron 5
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("destroyer", "2_155"); // Victory-Class Star Destroyer
                    put("interceptor", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EnhancedProtonTorpedoesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Enhanced Proton Torpedoes", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PROTON_TORPEDOES);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void EnhancedProtonTorpedoesDeploysOnlyOnXWingYWingOrBWingForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"), scn.GetLSCard("bwing"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("xwing"), scn.GetLSCard("ywing"), scn.GetLSCard("bwing")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("falcon")));
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** The X-wing fires at the given starship, drawing the given destiny. */
    private VirtualTableScenario GetFired(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard(target));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        if (target.equals("destroyer")) scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("pilot"));
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard(target))) scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }
    @Test
    public void EnhancedProtonTorpedoesAddsOneWhenTargetingCapitalStarship() {
        var scn = GetFired("destroyer", 5);
        assertEquals(5, scn.GetArmor(scn.GetDSCard("destroyer")));
        assertTrue(scn.GetDSCard("destroyer").isHit());
        scn = GetFired("destroyer", 4);
        assertFalse(scn.GetDSCard("destroyer").isHit());
    }
    @Test
    public void EnhancedProtonTorpedoesSubtractsOneWhenTargetingStarfighter() {
        var scn = GetFired("interceptor", 5);
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("interceptor")));
        assertTrue(scn.GetDSCard("interceptor").isHit());
        scn = GetFired("interceptor", 4);
        assertFalse(scn.GetDSCard("interceptor").isHit());
    }
}
