package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_12_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gungan", "12_7");
                    put("gungan2", "12_7");
                    put("electropole", "14_65");
                    put("courtyard", "12_81");
                    put("plains", "12_79");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void GunganWarriorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gungan").getBlueprint();

        assertEquals("Gungan Warrior", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GunganWarriorDeploysForOneLessToNabooSiteOpponentOccupies() {
        var scn = GetScenario();
        var gungan = scn.GetLSCard("gungan");
        var gungan2 = scn.GetLSCard("gungan2");
        var courtyard = scn.GetLSCard("courtyard");
        var plains = scn.GetLSCard("plains");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(courtyard, trooper);
        scn.MoveCardsToLSHand(gungan, gungan2);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(gungan, courtyard);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(gungan2, plains);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void GunganWarriorIsPowerPlusThreeWhileArmedWithAnElectropole() {
        var scn = GetScenario();
        var gungan = scn.GetLSCard("gungan");
        var gungan2 = scn.GetLSCard("gungan2");
        var electropole = scn.GetLSCard("electropole");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, gungan, gungan2);
        scn.AttachCardsTo(gungan, electropole);
        assertEquals(5, scn.GetPower(gungan));
        assertEquals(2, scn.GetPower(gungan2));
    }

    private boolean DrawsBattleDestiny(boolean anotherGungan) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("gungan"), scn.GetDSCard("trooper"));
        if (anotherGungan)
            scn.MoveCardsToLocation(site, scn.GetLSCard("gungan2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        return scn.LSDecisionAvailable("battle destiny?");
    }

    @Test
    public void GunganWarriorDrawsOneBattleDestinyOnlyWhileWithAnotherGungan() {
        assertTrue(DrawsBattleDestiny(true));
        assertFalse(DrawsBattleDestiny(false));
    }
}
