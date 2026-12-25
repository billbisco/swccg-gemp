package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_3_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wes", "3_25");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("wedge", "2_23");
                    put("cannon", "1_159");
                    put("rogue", "3_68");
                    put("dual", "3_74");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("star", "1_302");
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
    public void WesJansonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wes").getBlueprint();

        assertEquals("Wes Janson", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.GUNNER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.WES);
        }});
    }

    /** Light Side fires at the Star Destroyer (armor 6) from the Falcon with the given pilot; was it hit? */
    private boolean Hits(String pilot, boolean wesAboard, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("falcon"), scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        if (wesAboard)
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("wes"));
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("cannon"));
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("star")))
            scn.LSChooseCard(scn.GetDSCard("star"));
        scn.PassAllResponses();
        return scn.GetDSCard("star").isHit();
    }

    @Test
    public void WesJansonAddsOneToWeaponDestinyOfStarshipHeIsAboardAsPassenger() {
        assertFalse(Hits("han", false, 6));
        assertTrue(Hits("han", true, 6));
        assertFalse(Hits("han", true, 5));
    }

    @Test
    public void WesJansonAddsThreeToWeaponDestinyWithWedge() {
        assertTrue(Hits("wedge", true, 4));
        assertFalse(Hits("wedge", true, 3));
    }

    /** Rogue 3 with Luke piloting fires a Dual Laser Cannon (-1 against a character) at Vader (defense value 6). */
    @Test
    public void WesJansonAddsThreeToWeaponDestinyAboardRogue3() {
        for (int destiny : new int[]{4, 5}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"), scn.GetDSCard("vader"));
            scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("luke"));
            scn.BoardAsPassenger(scn.GetLSCard("rogue"), scn.GetLSCard("wes"));
            scn.AttachCardsTo(scn.GetLSCard("rogue"), scn.GetLSCard("dual"));
            scn.EnsureLSForcePile(4);
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(scn.GetLSCard("dual"));
            if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")))
                scn.LSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            assertEquals(destiny == 5, scn.GetDSCard("vader").isHit());
        }
    }
}
