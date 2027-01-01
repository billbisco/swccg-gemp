package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_221_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_55");
                    put("ship", "221_71");
                    put("xwing", "1_146");
                    put("cylinders", "211_53");
                    put("tatooine", "1_127");
                    put("foe", "1_28");
                }},
                new HashMap<>() {{
                    put("damage", "1_222");
                    put("star", "1_301");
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
    public void ClonePilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Clone Pilot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLONE_TROOPER);
        }});
    }

    @Test
    public void ClonePilotAddsTwoToPowerAndOneToDefenseValueOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        int defense = scn.GetDefense(scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getPower() + 2, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
        assertEquals(defense + 1, scn.GetDefense(scn.GetLSCard("xwing")));
        assertEquals(3, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void ClonePilotIsForfeitPlusOneWhilePilotingCloneArmyStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"), scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        assertEquals(3 + 1, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ClonePilotStackedFaceUpOnCloningCylindersMayCancelLateralDamage() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("cylinders"));
        scn.StackCardsOn(scn.GetLSCard("cylinders"), scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ship"));
        scn.MoveCardsToDSHand(scn.GetDSCard("damage"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("damage"));
        scn.DSChooseCard(scn.GetLSCard("tatooine"));
        scn.DSChooseCard(scn.GetLSCard("ship"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("damage"));
    }
}
