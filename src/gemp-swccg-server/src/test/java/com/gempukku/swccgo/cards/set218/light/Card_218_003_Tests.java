package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Master Qui-Gon With Lightsaber */
public class Card_218_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "218_3"); // Master Qui-Gon With Lightsaber
                    put("ridge", "3_62"); // North Ridge
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("creature", "3_93"); // Wampa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MasterQuiGonWithLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Master Qui-Gon With Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_18);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetFired(int destiny1, int destiny2) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MasterQuiGonWithLightsaberHitsCharacterWhichIsForfeitZeroIfTotalOfTwoDestinyIsMoreThanDefenseValue() {
        var scn = GetFired(4, 3);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = GetFired(3, 3);
        assertFalse(scn.GetDSCard("vader").isHit());
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void MasterQuiGonWithLightsaberMayTargetCreature() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("card"), scn.GetDSCard("creature"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetLSCard("ridge"), "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("creature"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("creature").isHit());
    }
}
