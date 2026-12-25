package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cara Dune With Heavy Blaster Rifle */
public class Card_219_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "219_30"); // Cara Dune With Heavy Blaster Rifle
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("alderaan", "1_281"); // Alderaan
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaraDuneWithHeavyBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cara Dune With Heavy Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.GAMBLER);
            add(Keyword.TROOPER);
        }});
    }

    @Test
    public void CaraDuneWithHeavyBlasterRiflePermanentWeaponMayFireTwiceAndReducesForfeitByThreeEachTime() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        for (int shot = 1; shot <= 2; ++shot) {
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
            scn.LSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            assertTrue(scn.GetDSCard("vader").isHit());
            assertEquals(8 - 3 * shot, scn.GetForfeit(scn.GetDSCard("vader")));
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Fire"));
    }

    @Test
    public void CaraDuneWithHeavyBlasterRiflePermanentWeaponMissesWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").isHit());
    }

    private int GetDrain(boolean blownAway) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("alderaan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        if (blownAway) {
            var action = new TopLevelGameTextAction(scn.GetDSCard("vader"), scn.DS, scn.GetDSCard("vader").getCardId());
            scn.carryOutEffectInPhaseActionByPlayer(scn.DS, scn.GetDSCard("vader"), new BlowAwayEffect(action, scn.GetDSCard("alderaan")));
            scn.PassAllResponses();
            assertTrue(scn.GetDSCard("alderaan").isBlownAway());
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void CaraDuneWithHeavyBlasterRifleAddsOneToForceDrainHereWhenAlderaanIsBlownAway() {
        assertEquals(1, GetDrain(false));
        assertEquals(1 + 1, GetDrain(true));
    }
}
