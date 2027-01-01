package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_9_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("center", "9_58");
                    put("homeOne", "9_74");
                    put("luke", "1_19");
                    put("scoundrel", "2_1");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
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
    public void HomeOneWarRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("center").getBlueprint();

        assertEquals("Home One: War Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    @Test
    public void HomeOneWarRoomForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("center"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("center")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("center")));
    }

    @Test
    public void HomeOneWarRoomMakesHomeOneDeployMinusFiveAndPowerPlusThreeWithRebelInControl() {
        //test1: controlled with a Rebel
        //test2: controlled with an alien
        //test3: contested
        for (int i = 1; i <= 3; ++i) {
            var scn = GetScenario();
            var homeOne = scn.GetLSCard("homeOne");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("center"));
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("center"), scn.GetLSCard(i == 2 ? "scoundrel" : "luke"));
            if (i == 3)
                scn.MoveCardsToLocation(scn.GetLSCard("center"), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(homeOne);
            scn.EnsureLSForcePile(14);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(homeOne, scn.GetLSCard("tatooine"));
            assertEquals(i == 1 ? 7 : 12, force - scn.GetLSForcePileCount());
            assertEquals(i == 1 ? 12 : 9, scn.game().getModifiersQuerying().getPower(scn.gameState(), homeOne), scn.epsilon);
        }
    }

    @Test
    public void HomeOneWarRoomReducesDarkSideForceDrainByOne() {
        var scn = GetScenario();
        var room = scn.GetLSCard("center");
        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(room);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void HomeOneWarRoomAddsBattleDestinyOnlyWhenDarkSideInitiates() {
        for (boolean darkInitiates : new boolean[]{true, false}) {
            var scn = GetScenario();
            var room = scn.GetLSCard("center");
            scn.StartGame();
            scn.MoveLocationToTable(room);
            scn.MoveCardsToLocation(room, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            if (darkInitiates) {
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(room);
                scn.PassAllResponses();
            } else {
                scn.LSStartBattleAndSkipToWeaponsSegment(room);
            }
            assertEquals(darkInitiates ? 2 : 1, scn.GetDSBattleDestinyCount());
            assertEquals(1, scn.GetLSBattleDestinyCount());
        }
    }
}
