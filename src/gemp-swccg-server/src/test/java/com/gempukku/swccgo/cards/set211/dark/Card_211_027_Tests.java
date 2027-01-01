package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_211_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("clone", "210_9");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "211_27");
                    put("prisoner", "211_11");
                    put("tk", "1_194");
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
    public void InvisibleHandObservatoryEntranceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Invisible Hand: Observatory Entrance", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.EPISODE_I);
            add(Icon.STARSHIP_SITE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void InvisibleHandObservatoryEntranceAddsOneToDarkCharactersPowerWhileInsidiousPrisonerHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        int light = scn.GetPower(scn.GetLSCard("rebel"));
        int dark = scn.GetPower(scn.GetDSCard("tk"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("prisoner"));
        assertEquals(dark + 1, scn.GetPower(scn.GetDSCard("tk")));
        assertEquals(light, scn.GetPower(scn.GetLSCard("rebel")));
    }

    @Test
    public void InvisibleHandObservatoryEntranceAddsOneToLightCharactersDefenseValueWhileCloneArmyCharacterHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        int light = scn.GetDefense(scn.GetLSCard("rebel"));
        int dark = scn.GetDefense(scn.GetDSCard("tk"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("clone"));
        assertEquals(light + 1, scn.GetDefense(scn.GetLSCard("rebel")));
        assertEquals(dark, scn.GetDefense(scn.GetDSCard("tk")));
    }
}
