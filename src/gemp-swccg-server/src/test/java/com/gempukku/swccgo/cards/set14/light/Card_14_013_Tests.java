package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_14_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guard", "14_13");
                    put("nass", "14_5");
                    put("warrior", "12_7");
                    put("naboo", "12_78");
                    put("plains", "12_74");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("vader", "1_168");
                    put("battle_plains", "12_170");
                    put("courtyard", "12_172");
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
    public void GunganGuardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guard").getBlueprint();

        assertEquals("Gungan Guard", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void GunganGuardKeepsYourGunganLeadersPresentFromBeingTargetedByWeapons() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var nass = scn.GetLSCard("nass");
        var warrior = scn.GetLSCard("warrior");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, guard, nass, warrior, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.DSUseCardAction(rifle, "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(guard, warrior));
        assertTrue(scn.DSHasCardChoiceNotAvailable(nass));
    }

    private int battleDestinyTotalAndPower(VirtualTableScenario scn, PhysicalCardImpl site, boolean defending, int expectedPower) {
        var guard = scn.GetLSCard("guard");
        var nass = scn.GetLSCard("nass");
        var warrior = scn.GetLSCard("warrior");
        var trooper = scn.GetDSCard("trooper");

        scn.MoveCardsToLocation(site, guard, nass, trooper);
        scn.LSActivateForceCheat(1);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(defending ? VirtualTableScenario.DS : VirtualTableScenario.LS, site);
        assertEquals(expectedPower, scn.GetPower(guard));
        scn.MoveCardsToTopOfLSReserveDeck(warrior);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void GunganGuardIsPowerPlusFourAndAddsThreeToGungansDrawnWhileDefendingOnNaboo() {
        var scn = GetScenario();
        var courtyard = scn.GetDSCard("courtyard");

        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        assertEquals(3 + 3, battleDestinyTotalAndPower(scn, courtyard, true, 4));
    }

    @Test
    public void GunganGuardGetsNothingWhileAttackingOnNaboo() {
        var scn = GetScenario();
        var courtyard = scn.GetDSCard("courtyard");

        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        assertEquals(3, battleDestinyTotalAndPower(scn, courtyard, false, 0));
    }

    @Test
    public void GunganGuardGetsNothingWhileDefendingElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(3, battleDestinyTotalAndPower(scn, scn.GetDSStartingLocation(), true, 0));
    }

    @Test
    public void GunganGuardRequiresTwoExtraForceToUseLandspeed() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var courtyard = scn.GetDSCard("courtyard");
        var battle_plains = scn.GetDSCard("battle_plains");

        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        scn.MoveLocationToTable(battle_plains);
        scn.MoveCardsToLocation(courtyard, guard);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(guard, battle_plains);
        scn.PassAllResponses();
        assertAtLocation(battle_plains, guard);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
