package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Logray */
public class Card_8_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_20"); // Logray
                    put("forest", "8_72"); // Endor: Dense Forest
                    put("luke", "1_19"); // Luke Skywalker
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                    put("tribesman", "8_13"); // Ewok Tribesman
                    put("endor", "8_68"); // Endor
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LograyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Logray", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.EWOK, card.getSpecies());
    }

    @Test
    public void LograyDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetLSCard("forest"));
        assertAtLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
    }
    @Test
    public void LograyMayNotDeployOffEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void LograyPowerAndForfeitPlusOneForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("forest")));
        assertEquals(0 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1 + 2, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(0, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("card")));
    }

    /** Luke, perhaps with an Ewok, draws a 3 for battle destiny against Vader at Hidden Forest Trail; Logray is at the given site. */
    private VirtualTableScenario GetBattleDestiny(boolean ewok, boolean lograyOnEndor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        scn.MoveCardsToLocation(lograyOnEndor ? scn.GetLSCard("forest") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("trail"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (ewok) scn.MoveCardsToLocation(scn.GetLSCard("trail"), scn.GetLSCard("tribesman"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("trail"));
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }
    @Test
    public void LograyAddsOneToTotalBattleDestinyWhereYouHaveEwokAtEndorSite() {
        assertEquals(3 + 1, GetBattleDestiny(true, true).GetLSTotalDestiny());
        assertEquals(3, GetBattleDestiny(false, true).GetLSTotalDestiny());
        assertEquals(3, GetBattleDestiny(true, false).GetLSTotalDestiny());
    }
}
