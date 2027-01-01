package com.gempukku.swccgo.cards.set14.dark;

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

/** Droid Starfighter Laser Cannons */
public class Card_14_127_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "14_127"); // Droid Starfighter Laser Cannons
                    put("droid", "12_181"); // Droid Starfighter
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DroidStarfighterLaserCannonsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Droid Starfighter Laser Cannons", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void DroidStarfighterLaserCannonsDeploysOnlyOnYourDroidStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("droid"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("droid"), scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("droid"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("droid"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void DroidStarfighterLaserCannonsHitsIfDestinyIsMoreThanDefenseValue() {
        var scn = GetFired(5);
        assertTrue(scn.GetLSCard("xwing").isHit());
        scn = GetFired(4);
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void DroidStarfighterLaserCannonsMakesTargetPowerZeroUntilEndOfTurnIfDestinyPlusOneEqualsDefenseValue() {
        var scn = GetFired(3);
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertEquals(0, scn.GetPower(scn.GetLSCard("xwing")));
        scn = GetFired(2);
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
    }
}
