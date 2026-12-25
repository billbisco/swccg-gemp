package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1_063_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("rycar", "1_63");
					put("rycar2", "1_63");
					put("luke", "1_19");
					put("han", "1_11");
				}},
				new HashMap<>() {{
					put("vader", "1_168");
					put("alter", "12_145");
				}},
				20,
				20,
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
	public void RycarRyjerdStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("rycar").getBlueprint();
		assertEquals("Rycar Ryjerd", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.EFFECT);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.DEPLOYS_ON_CHARACTERS);
		}});
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private void Deploy(VirtualTableScenario scn, String effect, String option, String character) {
		scn.LSPlayCard(scn.GetLSCard(effect), option);
		scn.LSChooseCard(scn.GetLSCard(character));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard(effect)));
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
		scn.MoveCardsToLSHand(scn.GetLSCard("rycar"), scn.GetLSCard("rycar2"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		return scn;
	}

	@Test
	public void RycarRyjerdGivesNonSmugglerSmugglerSkill() {
		var scn = Start();
		var luke = scn.GetLSCard("luke");
		assertFalse(scn.HasKeyword(luke, Keyword.SMUGGLER));
		Deploy(scn, "rycar", "Deploy on non-smuggler", "luke");
		assertTrue(scn.HasKeyword(luke, Keyword.SMUGGLER));
		assertEquals(3, scn.GetPower(luke));
		//a second copy now finds a smuggler
		scn.DSPass();
		Deploy(scn, "rycar2", "Deploy on smuggler", "luke");
		assertEquals(4, scn.GetPower(luke));
	}

	@Test
	public void RycarRyjerdMakesSmugglerPowerPlusOne() {
		var scn = Start();
		assertEquals(3, scn.GetPower(scn.GetLSCard("han")));
		Deploy(scn, "rycar", "Deploy on smuggler", "han");
		assertEquals(4, scn.GetPower(scn.GetLSCard("han")));
	}

	@Test
	public void RycarRyjerdIsImmuneToAlter() {
		var scn = Start();
		Deploy(scn, "rycar", "Deploy on smuggler", "han");
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
		scn.SkipToDSTurn(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
	}
}
