package com.gempukku.swccgo.cards.set200.light;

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
import static org.junit.Assert.assertTrue;

/** Commander Cody */
public class Card_200_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_6"); // Cody
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("rex", "200_3"); // Rex
                    put("clone", "210_9"); // Clone Trooper
                    put("clone2", "210_9"); // Clone Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("droideka", "200_80"); // Droideka
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommanderCodyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Commander Cody", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.CLONE_TROOPER);
        }});
    }

    @Test
    public void CommanderCodyDeploysMinusOneToSameSiteAsObiWan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void CommanderCodySeparatistCardsArePowerAndDefenseValueMinusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droideka"), scn.GetDSCard("trooper"));
        int power = scn.GetPower(scn.GetDSCard("droideka"));
        int defense = scn.GetDefense(scn.GetDSCard("droideka"));
        int other = scn.GetPower(scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(power - 1, scn.GetPower(scn.GetDSCard("droideka")));
        assertEquals(defense - 1, scn.GetDefense(scn.GetDSCard("droideka")));
        assertEquals(other, scn.GetPower(scn.GetDSCard("trooper")));
    }

    private VirtualTableScenario GetBattle(String...companions) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        for (String companion : companions)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(companion));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(0);
        scn.PassWeaponsSegmentActions();
        return scn;
    }

    private void CancelBattleDestiny(VirtualTableScenario scn) {
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void CommanderCodyMayCancelJustDrawnBattleDestinyWithRexOrTwoOfYourClones() {
        CancelBattleDestiny(GetBattle("rex"));
        CancelBattleDestiny(GetBattle("clone", "clone2"));
    }

    @Test
    public void CommanderCodyMayNotCancelBattleDestinyWithOneClone() {
        var scn = GetBattle("clone");
        scn.SkipBattleDestinyDraws(true);
        assertTrue(scn.GetDSTotalDestiny() >= 4);
    }
}
