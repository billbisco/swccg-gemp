package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Tatooine: Jundland Wastes */
public class Card_106_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "106_8"); // Tatooine: Jundland Wastes
                    put("luke", "1_19"); // Luke Skywalker
                    put("vaporator", "1_41"); // Vaporator
                }},
                new HashMap<>() {{
                    put("raider", "1_196"); // Tusken Raider
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JundlandWastesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Jundland Wastes", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Total of the Force drain by the player on turn at the site. */
    private int GetLightSidesForceDrain(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void JundlandWastesAddsOneToLightSidesForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(1 + 1, GetLightSidesForceDrain(scn));
    }

    @Test
    public void JundlandWastesAddsTwoToLightSidesForceDrainWithVaporatorPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("vaporator"));
        assertEquals(1 + 2, GetLightSidesForceDrain(scn));
    }

    /** Total of the Dark Side Force drain at the site. */
    private int GetDarkSidesForceDrain(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), characters);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void JundlandWastesAddsOneToDarkSidesForceDrainOnlyWithTuskenRaiderPresent() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1 + 1, GetDarkSidesForceDrain(scn, scn.GetDSCard("vader"), scn.GetDSCard("raider")));
    }

    @Test
    public void JundlandWastesDoesNotAddToDarkSidesForceDrainWithoutTuskenRaider() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, GetDarkSidesForceDrain(scn, scn.GetDSCard("vader")));
    }
}
