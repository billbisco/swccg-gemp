package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** SFS L-s9.3 Laser Cannons */
public class Card_7_324_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "7_324"); // SFS L-s9.3 Laser Cannons
                    put("interceptor", "9_175"); // TIE Interceptor
                    put("tie", "1_304"); // TIE Fighter
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("avenger", "4_172"); // TIE Avenger
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SFSLs93LaserCannonsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("SFS L-s9.3 Laser Cannons", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void SFSLs93LaserCannonsDeploysOnTIEAvengerInterceptorOrDefenderOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var interceptor = scn.GetDSCard("interceptor");
        var tie = scn.GetDSCard("tie");
        var defender = scn.GetDSCard("defender");
        var avenger = scn.GetDSCard("avenger");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, interceptor, tie, defender, avenger);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoicesAvailable(interceptor, defender, avenger));
        assertTrue(scn.DSHasCardChoiceNotAvailable(tie));
        scn.DSChooseCard(interceptor);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(interceptor, card));
    }

    @Test
    public void SFSLs93LaserCannonsHitsStarfighterWhenDestinyPlusForceUsedExceedsDefenseValue() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var dsSite = scn.GetDSStartingLocation();

        Fire(scn, 1, 4);
        assertTrue(xwing.isHit());
        assertAtLocation(dsSite, xwing);
    }

    @Test
    public void SFSLs93LaserCannonsMissesWhenDestinyPlusForceUsedOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var dsSite = scn.GetDSStartingLocation();

        Fire(scn, 1, 3);
        assertFalse(xwing.isHit());
        assertAtLocation(dsSite, xwing);
    }

    @Test
    public void SFSLs93LaserCannonsLosesStarfighterWhenThreeForceUsed() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");

        Fire(scn, 3, 2);
        assertInZone(Zone.LOST_PILE, xwing);
    }

    private void Fire(VirtualTableScenario scn, int forceUsed, int destiny) {
        var card = scn.GetDSCard("card");
        var interceptor = scn.GetDSCard("interceptor");
        var xwing = scn.GetLSCard("xwing");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, interceptor, xwing);
        scn.AttachCardsTo(interceptor, card);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(xwing);
        scn.DSDecided(forceUsed);
        scn.PassAllResponses();
        assertEquals(force - forceUsed, scn.GetDSForcePileCount());
    }
}
