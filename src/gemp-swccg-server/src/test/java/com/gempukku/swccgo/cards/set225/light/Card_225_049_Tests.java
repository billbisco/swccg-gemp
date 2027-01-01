package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lando With Blaster Rifle */
public class Card_225_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "1_147"); // Y-wing
                    put("kessel", "1_126"); // Kessel
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("gift", "1_82"); // Gift Of The Mentor
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "225_49"); // Lando With Blaster Rifle
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr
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
    public void LandoWithBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando With Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_25);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LANDO);
        }});
    }
    private VirtualTableScenario FireAt(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard(target));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LandoWithBlasterRifleAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("ship"));
        int power = scn.GetPower(scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ship")));
    }

    @Test
    public void LandoWithBlasterRifleHitsTargetAndMakesItsForfeitZeroIfDestinyPlusOneIsMoreThanDefenseValue() {
        var scn = FireAt("djas", 4);
        assertTrue(scn.GetDSCard("djas").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("djas")));
        scn = FireAt("djas", 3);
        assertFalse(scn.GetDSCard("djas").isHit());
    }
    /** Light Side draws the given battle destinies with three cards in its Lost Pile. */
    private VirtualTableScenario TotalBattleDestiny(int... destinies) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("obi"), scn.GetLSCard("luke"), scn.GetDSCard("djas"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift"));
        scn.EnsureLSForcePile(4);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        if (destinies.length > 1) {
            scn.LSPlayCard(scn.GetLSCard("gift"), "Add two battle destiny");
            scn.PassAllResponses();
            scn.DSPass();
        }
        for (int destiny : destinies) scn.PrepareLSDestiny(destiny);
        return scn;
    }
    @Test
    public void LandoWithBlasterRifleRetrievesOneForceIfTotalBattleDestinyIsOdd() {
        var scn = TotalBattleDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
    }
    @Test
    public void LandoWithBlasterRifleRetrievesTwoForceIfTotalBattleDestinyIsEleven() {
        var scn = TotalBattleDestiny(0, 6, 5);
        int lost = scn.GetLSLostPileCount();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetLSLostPileCount());
    }
    @Test
    public void LandoWithBlasterRifleRetrievesNothingIfTotalBattleDestinyIsEven() {
        var scn = TotalBattleDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(4, scn.GetUnpaidDSAttrition());
        assertEquals(3, scn.GetLSLostPileCount());
    }
}
