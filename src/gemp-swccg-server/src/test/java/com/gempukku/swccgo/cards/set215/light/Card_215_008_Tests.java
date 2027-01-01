package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

public class Card_215_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hangar", "215_8");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("warRoom", "1_287");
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
    public void DeathStarHangar327StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hangar").getBlueprint();

        assertEquals("Death Star: Hangar 327", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hangar")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("hangar")));
        assertEquals("While Obi-Wan alone here, he is immune to attrition.", card.getLocationLightSideGameText());
        assertEquals("While Obi-Wan alone here, Vader may not Force drain on Death Star.", card.getLocationDarkSideGameText());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarHangar327MakesObiWanImmuneToAttritionWhileAloneHere() {
        var scn = GetScenario();
        var hangar = scn.GetLSCard("hangar");
        var obiwan = scn.GetLSCard("obiwan");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hangar);
        scn.MoveCardsToLocation(hangar, obiwan);
        assertTrue(scn.IsImmuneToAttrition(obiwan));
        scn.MoveCardsToLocation(hangar, luke);
        assertFalse(scn.IsImmuneToAttrition(obiwan));
    }

    private boolean MayForceDrainAtWarRoom(String drainer, String atHangar) {
        var scn = GetScenario();
        var warRoom = scn.GetDSCard("warRoom");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hangar"));
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, scn.GetDSCard(drainer));
        scn.MoveCardsToLocation(scn.GetLSCard("hangar"), scn.GetLSCard(atHangar));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSForceDrainAvailable(warRoom);
    }

    @Test
    public void DeathStarHangar327KeepsVaderFromForceDrainingOnDeathStarWhileObiWanAloneHere() {
        assertFalse(MayForceDrainAtWarRoom("vader", "obiwan"));
        assertTrue(MayForceDrainAtWarRoom("vader", "luke"));
        assertTrue(MayForceDrainAtWarRoom("trooper", "obiwan"));
    }
}
