package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** CT-5385 (Tup) */
public class Card_209_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_3"); // CT-5385 (Tup)
                }},
                new HashMap<>() {{
                    put("djas", "1_171"); // Djas Puhr
                    put("spy", "1_195"); // Tonnika Sisters
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Ct5385TupStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("CT-5385 (Tup)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLONE_TROOPER);
        }});
    }
    /** Tup has fired his rifle at Djas Puhr (defense value 4), drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("djas"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("djas"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void Ct5385TupHitsForFreeWhenDestinyPlusTwoExceedsDefenseValue() {
        var scn = GetFired(3);
        assertTrue(scn.GetDSCard("djas").isHit());
    }

    @Test
    public void Ct5385TupMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetFired(2);
        assertFalse(scn.GetDSCard("djas").isHit());
    }

    @Test
    public void Ct5385TupFiresAtUndercoverSpyDuringEitherMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToOpponentLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetDSCard("spy"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire weapon at undercover spy");
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("spy")); // hit outside battle
    }

    @Test
    public void Ct5385TupDoesNotFireInMovePhaseAtCharacterNotUndercover() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Fire"));
    }
}
