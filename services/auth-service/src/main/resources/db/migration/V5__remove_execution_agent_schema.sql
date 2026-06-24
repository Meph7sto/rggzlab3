-- Remove retired workflow tables.
DROP TABLE IF EXISTS requirement_actors CASCADE;
DROP TABLE IF EXISTS container_state_store CASCADE;
DROP TABLE IF EXISTS agent_runs CASCADE;
DROP TABLE IF EXISTS agent_runtime_registry CASCADE;
DROP TABLE IF EXISTS execution_subgraphs CASCADE;
DROP TABLE IF EXISTS execution_edges CASCADE;
DROP TABLE IF EXISTS execution_nodes CASCADE;
DROP TABLE IF EXISTS execution_containers CASCADE;
DROP TABLE IF EXISTS execution_graphs CASCADE;
