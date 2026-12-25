package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** X-wing Laser Cannon */
public class Card_7_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_162"); // X wing Laser Cannon
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void XWingLaserCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("X-wing Laser Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void XWingLaserCannonDeploysOnlyOnYourXWing() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("ywing")));
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetFired(int force, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("tatooine"));
        int before = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.LSDecided(force);
        scn.PassAllResponses();
        assertEquals(before - force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void XWingLaserCannonAddsForceUsedToDestinyToHitStarfighter() {
        var scn = GetFired(1, 3);
        assertTrue(scn.GetDSCard("tie").isHit());
        scn = GetFired(0, 3);
        assertFalse(scn.GetDSCard("tie").isHit());
    }

    @Test
    public void XWingLaserCannonMakesTargetLostInsteadIfThreeForceUsed() {
        var scn = GetFired(3, 1);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
    }
}
