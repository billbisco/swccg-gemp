package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_14_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "14_27");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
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
    public void QuiGonJinnWithLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Qui-Gon Jinn With Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.QUIGON);
        }});
    }

    @Test
    public void QuiGonJinnWithLightsaberAddsOneBattleDestinyIfWithMaul() {
        for (String who : new String[]{"maul", "vader"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetDSCard(who));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(who.equals("maul") ? 2 : 1, scn.GetLSBattleDestinyCount());
        }
    }

    /** Qui-Gon fires at Vader (defense value 6) for free; the two destinies drawn are given. */
    private VirtualTableScenario Fire(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(first);
        scn.PrepareLSDestiny(second);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("quigon"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void QuiGonJinnWithLightsaberHitsAndResetsForfeitWhenTotalDestinyIsGreater() {
        var scn = Fire(4, 3);
        assertTrue(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
    }

    @Test
    public void QuiGonJinnWithLightsaberMissesWhenTotalDestinyEqualsDefenseValue() {
        var scn = Fire(4, 2);
        assertFalse(scn.GetDSCard("vader").isHit());
        assertEquals(8, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
    }
}
