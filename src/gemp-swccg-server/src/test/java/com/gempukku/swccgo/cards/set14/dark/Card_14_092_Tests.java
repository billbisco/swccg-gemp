package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Tank Commander */
public class Card_14_092_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "14_92"); // Tank Commander
                    put("assaultLeader", "14_120"); // AAT Assault Leader
                    put("tempestScout2", "8_173"); // Tempest Scout 2
                    put("battleDroid", "14_73"); // Battle Droid Officer
                    put("lin", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("chasmDroid", "14_73"); // Battle Droid Officer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TankCommanderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tank Commander", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getArmor(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.PRESENCE);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.OFFICER_BATTLE_DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
    }

    /** Tank Commander pilots this vehicle at Marketplace, or stands beside AAT Assault Leader. */
    private VirtualTableScenario GetPilotingScenario(String vehicle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (vehicle == null)
            scn.MoveCardsToLocation(site, scn.GetDSCard("assaultLeader"), scn.GetDSCard("card"));
        else {
            scn.MoveCardsToLocation(site, scn.GetDSCard(vehicle));
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("card"));
        }
        return scn;
    }

    @Test
    public void TankCommanderAddsThreeToPowerOnlyOfAnAATHePilots() {
        var aat = GetPilotingScenario("assaultLeader");
        assertEquals(6 + 3, aat.GetPower(aat.GetDSCard("assaultLeader")));
        var other = GetPilotingScenario("tempestScout2");
        assertEquals(3, other.GetPower(other.GetDSCard("tempestScout2")));
    }

    private int GetForfeit(String vehicle) {
        var scn = GetPilotingScenario(vehicle);
        return scn.GetForfeit(scn.GetDSCard("card"));
    }

    @Test
    public void TankCommanderIsForfeitPlusTwoOnlyWhilePilotingAnAAT() {
        assertEquals(3 + 2, GetForfeit("assaultLeader"));
        assertEquals(3, GetForfeit("tempestScout2"));
        assertEquals(3, GetForfeit(null));
    }

    private int GetBattleDestinyCount(String vehicle, boolean withAbility) {
        var scn = GetPilotingScenario(vehicle);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        if (withAbility)
            scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void TankCommanderDrawsOneBattleDestinyIfUnableToOtherwiseOnlyWhilePilotingAnAAT() {
        assertEquals(1, GetBattleDestinyCount("assaultLeader", false));
        assertEquals(0, GetBattleDestinyCount("tempestScout2", false));
        assertEquals(0, GetBattleDestinyCount(null, false));
    }

    @Test
    public void TankCommanderDoesNotAddASecondBattleDestiny() {
        assertEquals(1, GetBattleDestinyCount("assaultLeader", true));
    }

    private float GetImmunity(String vehicle, String character) {
        var scn = GetPilotingScenario(vehicle);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("battleDroid"), scn.GetDSCard("lin"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("chasmDroid"));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard(character));
    }

    @Test
    public void TankCommanderMakesYourOtherPresenceDroidsAtSameSiteImmuneToAttritionLessThanFour() {
        assertEquals(4, GetImmunity("assaultLeader", "battleDroid"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("assaultLeader", "card"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("assaultLeader", "lin"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("assaultLeader", "tarkin"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("assaultLeader", "chasmDroid"), VirtualTableScenario.epsilon);
    }

    @Test
    public void TankCommanderDoesNotGiveImmunityUnlessPilotingAnAAT() {
        assertEquals(0, GetImmunity("tempestScout2", "battleDroid"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity(null, "battleDroid"), VirtualTableScenario.epsilon);
    }
}
