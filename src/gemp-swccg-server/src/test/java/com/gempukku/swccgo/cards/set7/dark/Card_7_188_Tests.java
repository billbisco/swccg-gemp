package com.gempukku.swccgo.cards.set7.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_7_188_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("lyn", "7_188");
                    put("fett", "5_91");
                    put("bossk", "4_92");
                    put("greeata", "7_179");
                    put("stormtrooper", "1_194");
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
    public void LynMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lyn").getBlueprint();

        assertEquals("Lyn Me", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
        }});
    }

    @Test
    public void LynMeMakesBountyHuntersDeployOneLessAndBobaFettFreeToSameSite() {
        var scn = GetScenario();
        var lyn = scn.GetDSCard("lyn");
        var fett = scn.GetDSCard("fett");
        var bossk = scn.GetDSCard("bossk");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, lyn);
        scn.MoveCardsToDSHand(fett, bossk);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(fett);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCard(bossk);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    private int opponentsPowerLoss(VirtualTableScenario scn, boolean withGreeata, String... opponents) {
        var lyn = scn.GetDSCard("lyn");
        var greeata = scn.GetDSCard("greeata");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        int power = 0;

        scn.StartGame();
        scn.MoveCardsToLocation(site, lyn, stormtrooper);
        if (withGreeata) {
            scn.MoveCardsToLocation(site, greeata);
        }
        for (String name : opponents) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
            power += scn.GetPower(scn.GetLSCard(name));
        }
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        return power - scn.GetLSTotalPower();
    }

    @Test
    public void LynMeSubtractsNumberOfYourMusiciansPresentFromOpponentsTotalPower() {
        var scn = GetScenario();
        assertEquals(1, opponentsPowerLoss(scn, false, "trooper"));
        assertEquals(2, opponentsPowerLoss(GetScenario(), true, "trooper", "trooper2"));
    }

    @Test
    public void LynMeSubtractsTwoMoreForLukeOrHanAndFourMoreForBoth() {
        var scn = GetScenario();
        assertEquals(3, opponentsPowerLoss(scn, false, "luke"));
        assertEquals(3, opponentsPowerLoss(GetScenario(), false, "han"));
        assertEquals(5, opponentsPowerLoss(GetScenario(), false, "luke", "han"));
    }
}
