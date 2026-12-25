package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("panaka", "12_2");
                    put("jarjar", "11_4");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("droid", "14_80");
                    put("rifle", "12_186");
                    put("nute", "12_112");
                }}
        );
    }

    @Test
    public void InfantryBattleDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("Infantry Battle Droid", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFANTRY_BATTLE_DROID);
        }});
        assertEquals(4, card.getArmor(), scn.epsilon);
    }

    @Test
    public void InfantryBattleDroidIsPowerPlusOneInBattleYouInitiate() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid, luke);
        assertEquals(2, scn.GetPower(droid));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(2 + 1, scn.GetPower(droid));
    }

    @Test
    public void InfantryBattleDroidIsNotStrongerInBattleOpponentInitiates() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid, luke);
        assertEquals(2, scn.GetPower(droid));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(2, scn.GetPower(droid));
    }

    @Test
    public void InfantryBattleDroidMakesOpponentLoseOneForceWhenItsBlasterHitsCharacter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");
        var rifle = scn.GetDSCard("rifle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid, luke);
        scn.AttachCardsTo(droid, rifle);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int lost = scn.GetLSLostPileCount();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void InfantryBattleDroidMakesNoForceLossWhenItsBlasterMisses() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var droid = scn.GetDSCard("droid");
        var rifle = scn.GetDSCard("rifle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid, luke);
        scn.AttachCardsTo(droid, rifle);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void InfantryBattleDroidSubtractsOneFromForfeitOfOpponentsGungansAndRepublicCharactersPresent() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var jarjar = scn.GetLSCard("jarjar");
        var trooper = scn.GetLSCard("trooper");
        var droid = scn.GetDSCard("droid");
        var nute = scn.GetDSCard("nute");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, panaka, jarjar, trooper, nute);
        int nuteForfeit = scn.GetForfeit(nute);
        assertEquals(6, scn.GetForfeit(panaka));
        assertEquals(3, scn.GetForfeit(jarjar));
        scn.MoveCardsToLocation(dsSite, droid);
        assertEquals(6 - 1, scn.GetForfeit(panaka));
        assertEquals(3 - 1, scn.GetForfeit(jarjar));
        assertEquals(2, scn.GetForfeit(trooper));
        assertTrue(scn.GetForfeit(nute) >= nuteForfeit);
    }
}
